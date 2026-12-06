package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.JwtClaimsConstant;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeEditPasswordDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.BaseException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import com.sky.vo.EmployeeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 员工业务实现。
 *
 * <p>所在层次：Service。负责员工模块的业务规则，数据访问委托 EmployeeMapper，
 * 返回给前端的数据统一转成 EmployeeVO（不含密码）。</p>
 *
 * <p>核心流程：
 * <ol>
 *   <li>登录：按用户名查员工 -> MD5 比对密码 -> 校验账号状态 -> 签发 JWT；</li>
 *   <li>修改密码：校验原始密码 -> 校验新密码格式和确认密码 -> 更新 password；</li>
 *   <li>新增：字段校验 -> 用户名预查重 -> 默认密码 MD5 -> status = 1 -> 插入；</li>
 *   <li>分页：规范化 page / pageSize -> PageHelper -> Employee 转 EmployeeVO；</li>
 *   <li>启用 / 禁用：校验状态和员工存在性 -> 禁止禁用当前登录账号 -> 动态更新；</li>
 *   <li>编辑：校验 id 和字段 -> 员工存在性 / 用户名唯一性 -> 只更新可编辑字段。</li>
 * </ol>
 * </p>
 *
 * <p>关键设计：
 * <ul>
 *   <li>新员工初始密码固定 123456，数据库保存 MD5 摘要；</li>
 *   <li>用户名唯一性先查一次给友好提示，数据库唯一索引仍是最终兜底；</li>
 *   <li>password / status / createTime 等字段不接受前端直接传入；</li>
 *   <li>公共字段由 AutoFillAspect 填充，业务代码里不手写；</li>
 *   <li>业务校验失败统一抛 BaseException，由全局异常处理器返回 code = 0。</li>
 * </ul>
 * </p>
 */
@Service // 声明为 Spring 业务层 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class EmployeeServiceImpl implements EmployeeService {

    /** 新员工初始密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private EmployeeMapper employeeMapper;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private JwtProperties jwtProperties;

    @Override // 重写父类 / 接口中的方法
    public EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        if (username == null || username.trim().isEmpty()) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        if (password == null || password.isEmpty()) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 1. 根据用户名查询员工
        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 2. 密码比对（数据库存的是 MD5）
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        if (!md5Password.equals(employee.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 3. 账号状态校验
        if (StatusConstant.DISABLE.equals(employee.getStatus())) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        // 4. 登录成功，生成 JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        log.info("员工登录成功：id={}, username={}", employee.getId(), employee.getUsername());

        // 5. 组装返回结果
        return EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();
    }

    @Override // 重写父类 / 接口中的方法
    public void editPassword(EmployeeEditPasswordDTO employeeEditPasswordDTO) {
        // 1. 基础校验：原始密码必填，新密码格式正确，两次输入一致
        if (employeeEditPasswordDTO == null
                || !StringUtils.hasText(employeeEditPasswordDTO.getOldPassword())) {
            throw new BaseException(MessageConstant.OLD_PASSWORD_REQUIRED);
        }
        if (!StringUtils.hasText(employeeEditPasswordDTO.getNewPassword())
                || !employeeEditPasswordDTO.getNewPassword().matches("^[a-zA-Z0-9]{6,20}$")) {
            throw new BaseException(MessageConstant.NEW_PASSWORD_INVALID);
        }
        if (!employeeEditPasswordDTO.getNewPassword().equals(employeeEditPasswordDTO.getAffirmPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_NOT_MATCH);
        }

        // 2. 当前员工 id 只从令牌上下文取，避免前端传入 id 修改他人密码
        Long currentId = BaseContext.getCurrentId();
        if (currentId == null) {
            throw new BaseException(MessageConstant.USER_NOT_LOGIN);
        }

        // 3. 查询包含密码摘要的员工记录，校验原始密码
        Employee employee = employeeMapper.getByIdWithPassword(currentId);
        if (employee == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_NOT_FOUND);
        }
        String oldPasswordMd5 = DigestUtils.md5DigestAsHex(
                employeeEditPasswordDTO.getOldPassword().getBytes(StandardCharsets.UTF_8));
        if (!oldPasswordMd5.equals(employee.getPassword())) {
            throw new BaseException(MessageConstant.OLD_PASSWORD_ERROR);
        }

        // 4. 只更新 password；update_time / update_user 由 AutoFillAspect 填充。
        // 不校验影响行数：MySQL 在新旧密码相同时可能返回 0，但这并不代表修改失败。
        Employee updateEmployee = Employee.builder()
                .id(currentId)
                .password(DigestUtils.md5DigestAsHex(
                        employeeEditPasswordDTO.getNewPassword().getBytes(StandardCharsets.UTF_8)))
                .build();
        employeeMapper.update(updateEmployee);
        log.info("员工修改密码成功：id={}", currentId);
    }

    @Override // 重写父类 / 接口中的方法
    public void save(EmployeeDTO employeeDTO) {
        validateEmployee(employeeDTO);

        // 用户名唯一性先查一次，给前端友好提示；数据库唯一索引仍是最终兜底
        if (employeeMapper.getByUsername(employeeDTO.getUsername()) != null) {
            throw new BaseException(MessageConstant.USERNAME_EXISTS);
        }

        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employee.setPassword(DigestUtils.md5DigestAsHex(
                DEFAULT_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        employee.setStatus(StatusConstant.ENABLE);

        employeeMapper.insert(employee);
        log.info("新增员工成功：id={}, username={}", employee.getId(), employee.getUsername());
    }

    @Override // 重写父类 / 接口中的方法
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        int page = employeePageQueryDTO.getPage() == null || employeePageQueryDTO.getPage() < 1
                ? DEFAULT_PAGE : employeePageQueryDTO.getPage();
        int pageSize = employeePageQueryDTO.getPageSize() == null || employeePageQueryDTO.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE : Math.min(employeePageQueryDTO.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(page, pageSize);
        Page<Employee> pageResult = employeeMapper.pageQuery(employeePageQueryDTO);

        List<EmployeeVO> records = new ArrayList<>(pageResult.getResult().size());
        for (Employee employee : pageResult.getResult()) {
            records.add(toVO(employee));
        }
        return new PageResult(pageResult.getTotal(), records);
    }

    @Override // 重写父类 / 接口中的方法
    public void startOrStop(Integer status, Long id) {
        if (id == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_ID_REQUIRED);
        }
        if (!StatusConstant.ENABLE.equals(status) && !StatusConstant.DISABLE.equals(status)) {
            throw new BaseException(MessageConstant.INVALID_STATUS);
        }
        if (employeeMapper.getById(id) == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_NOT_FOUND);
        }
        // 避免管理员把自己禁用，导致下次无法登录
        if (StatusConstant.DISABLE.equals(status) && id.equals(BaseContext.getCurrentId())) {
            throw new BaseException(MessageConstant.CANNOT_DISABLE_SELF);
        }

        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .build();
        employeeMapper.update(employee);
        log.info("员工状态变更：id={}, status={}", id, status);
    }

    @Override // 重写父类 / 接口中的方法
    public EmployeeVO getById(Long id) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_NOT_FOUND);
        }
        return toVO(employee);
    }

    @Override // 重写父类 / 接口中的方法
    public void update(EmployeeDTO employeeDTO) {
        if (employeeDTO.getId() == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_ID_REQUIRED);
        }
        validateEmployee(employeeDTO);

        if (employeeMapper.getById(employeeDTO.getId()) == null) {
            throw new BaseException(MessageConstant.EMPLOYEE_NOT_FOUND);
        }
        Employee sameUsername = employeeMapper.getByUsername(employeeDTO.getUsername());
        if (sameUsername != null && !sameUsername.getId().equals(employeeDTO.getId())) {
            throw new BaseException(MessageConstant.USERNAME_EXISTS);
        }

        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employeeMapper.update(employee);
        log.info("编辑员工成功：id={}", employeeDTO.getId());
    }

    /**
     * 新增 / 编辑共用的字段校验
     */
    private void validateEmployee(EmployeeDTO employeeDTO) {
        if (!StringUtils.hasText(employeeDTO.getUsername())
                || !employeeDTO.getUsername().matches("^[a-zA-Z0-9_]{4,20}$")) {
            throw new BaseException(MessageConstant.INVALID_USERNAME);
        }
        if (!StringUtils.hasText(employeeDTO.getName())
                || employeeDTO.getName().length() < 2
                || employeeDTO.getName().length() > 20) {
            throw new BaseException(MessageConstant.INVALID_NAME);
        }
        if (!StringUtils.hasText(employeeDTO.getPhone())
                || !employeeDTO.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new BaseException(MessageConstant.INVALID_PHONE);
        }
        if (!"0".equals(employeeDTO.getSex()) && !"1".equals(employeeDTO.getSex())) {
            throw new BaseException(MessageConstant.INVALID_SEX);
        }
        if (!StringUtils.hasText(employeeDTO.getIdNumber())
                || !employeeDTO.getIdNumber().matches("^\\d{17}[0-9Xx]$")) {
            throw new BaseException(MessageConstant.INVALID_ID_NUMBER);
        }
    }

    private EmployeeVO toVO(Employee employee) {
        EmployeeVO employeeVO = new EmployeeVO();
        BeanUtils.copyProperties(employee, employeeVO);
        return employeeVO;
    }
}
