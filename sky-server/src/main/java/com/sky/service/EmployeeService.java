package com.sky.service;

import com.sky.dto.EmployeeLoginDTO;
import com.sky.vo.EmployeeLoginVO;

/**
 * 员工服务
 */
public interface EmployeeService {

    /**
     * 员工登录
     */
    EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO);
}
