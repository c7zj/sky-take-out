package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeEditPasswordDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.EmployeeLoginVO;
import com.sky.vo.EmployeeVO;

/**
 * 员工业务接口。
 *
 * <p>作用：定义员工模块的业务能力，Controller 面向接口调用，
 * 具体实现见 EmployeeServiceImpl。接口与实现分离便于替换实现和单元测试。</p>
 *
 * <p>方法覆盖：
 * <ul>
 *   <li>login：登录并签发 JWT；</li>
 *   <li>editPassword：修改当前登录员工密码；</li>
 *   <li>save：新增员工；</li>
 *   <li>pageQuery：分页查询；</li>
 *   <li>startOrStop：启用 / 禁用账号；</li>
 *   <li>getById：编辑回显；</li>
 *   <li>update：保存编辑。</li>
 * </ul>
 * </p>
 *
 * <p>注意：接口层不处理 HTTP 和 token，只表达业务语义；
 * 业务失败通过抛出 BaseException 表达。</p>
 */
public interface EmployeeService {

    /**
     * 员工登录
     */
    EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO);

    /**
     * 修改当前登录员工的密码
     */
    void editPassword(EmployeeEditPasswordDTO employeeEditPasswordDTO);

    /**
     * 新增员工
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 员工分页查询
     */
    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 启用 / 禁用员工账号
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据 id 查询员工（不含密码）
     */
    EmployeeVO getById(Long id);

    /**
     * 编辑员工信息
     */
    void update(EmployeeDTO employeeDTO);
}
