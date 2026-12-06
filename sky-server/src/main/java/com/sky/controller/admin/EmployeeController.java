package com.sky.controller.admin;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeEditPasswordDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.vo.EmployeeLoginVO;
import com.sky.vo.EmployeeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端员工接口。
 *
 * <p>所在层次：Controller。只负责接收参数、记录日志、调用 Service、
 * 用 Result 包装返回值，不写业务判断。前端请求 /api/employee/** 时，
 * 由 nginx 改写成 /admin/employee/**。</p>
 *
 * <p>接口清单：
 * <ul>
 *   <li>POST /admin/employee/login：员工登录（拦截器放行）；</li>
 *   <li>POST /admin/employee：新增员工；</li>
 *   <li>GET /admin/employee/page：分页查询；</li>
 *   <li>POST /admin/employee/status/{status}：启用 / 禁用账号；</li>
 *   <li>GET /admin/employee/{id}：编辑回显；</li>
 *   <li>PUT /admin/employee：保存编辑；</li>
 *   <li>PUT /admin/employee/editPassword：修改当前登录员工密码；</li>
 *   <li>POST /admin/employee/logout：退出登录。</li>
 * </ul>
 * </p>
 *
 * <p>注意：除登录外都需要请求头 token；日志中不要打印密码。</p>
 */
@RestController // @Controller + @ResponseBody：方法返回值自动序列化为 JSON
@RequestMapping("/admin/employee") // 请求路径映射：类级别定义统一前缀
@Api(tags = "员工相关接口") // Swagger 文档分组（标注在 Controller 上）
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class EmployeeController {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private EmployeeService employeeService;

    /**
     * 员工登录
     */
    @PostMapping("/login") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("员工登录") // Swagger 文档中的接口说明
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) { // 请求体 JSON 转为方法参数对象
        // 只记录用户名，避免把密码写进日志
        log.info("员工登录：{}", employeeLoginDTO.getUsername());
        EmployeeLoginVO employeeLoginVO = employeeService.login(employeeLoginDTO);
        return Result.success(employeeLoginVO);
    }

    /**
     * 员工退出登录
     * <p>
     * JWT 是无状态的，服务端不保存会话，这里只需返回成功；
     * 前端收到成功响应后自行清除本地 token。
     */
    @PostMapping("/logout") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("员工退出登录") // Swagger 文档中的接口说明
    public Result<Void> logout() {
        log.info("员工退出登录");
        return Result.success();
    }

    /**
     * 修改当前登录员工的密码
     */
    @PutMapping("/editPassword") // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("修改密码") // Swagger 文档中的接口说明
    public Result<Void> editPassword(@RequestBody EmployeeEditPasswordDTO employeeEditPasswordDTO) { // 请求体 JSON 转为方法参数对象
        log.info("员工修改密码");
        employeeService.editPassword(employeeEditPasswordDTO);
        return Result.success();
    }

    /**
     * 新增员工
     */
    @PostMapping // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("新增员工") // Swagger 文档中的接口说明
    public Result<Void> save(@RequestBody EmployeeDTO employeeDTO) { // 请求体 JSON 转为方法参数对象
        log.info("新增员工：{}", employeeDTO.getUsername());
        employeeService.save(employeeDTO);
        return Result.success();
    }

    /**
     * 员工分页查询
     */
    @GetMapping("/page") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("员工分页查询") // Swagger 文档中的接口说明
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("员工分页查询：{}", employeePageQueryDTO);
        PageResult pageResult = employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 启用 / 禁用员工账号
     */
    @PostMapping("/status/{status}") // POST 请求映射（@RequestMapping 的简写）
    @ApiOperation("启用禁用员工账号") // Swagger 文档中的接口说明
    public Result<Void> startOrStop(@PathVariable Integer status, @RequestParam Long id) { // @PathVariable 取 URL 路径变量，@RequestParam 取请求参数
        log.info("员工状态变更：id={}, status={}", id, status);
        employeeService.startOrStop(status, id);
        return Result.success();
    }

    /**
     * 根据 id 查询员工
     */
    @GetMapping("/{id}") // GET 请求映射（@RequestMapping 的简写）
    @ApiOperation("根据id查询员工") // Swagger 文档中的接口说明
    public Result<EmployeeVO> getById(@PathVariable Long id) { // 从 URL 路径占位符中提取参数
        log.info("根据id查询员工：{}", id);
        return Result.success(employeeService.getById(id));
    }

    /**
     * 编辑员工信息
     */
    @PutMapping // PUT 请求映射（@RequestMapping 的简写）
    @ApiOperation("编辑员工信息") // Swagger 文档中的接口说明
    public Result<Void> update(@RequestBody EmployeeDTO employeeDTO) { // 请求体 JSON 转为方法参数对象
        log.info("编辑员工：id={}, username={}", employeeDTO.getId(), employeeDTO.getUsername());
        employeeService.update(employeeDTO);
        return Result.success();
    }
}
