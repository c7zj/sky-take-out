package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工登录请求参数。
 *
 * <p>作用：接收前端登录表单提交的用户名和密码。
 * Controller 原样交给 Service：先按用户名查询员工，
 * 再把密码做 MD5 后与数据库中的摘要比对。</p>
 *
 * <p>注意：
 * <ul>
 *   <li>密码只用于本次比对，不能落日志、不能返回前端；</li>
 *   <li>这里不引入 Bean Validation，非空校验在 EmployeeServiceImpl.login 中完成；</li>
 *   <li>字段名必须与前端提交的 JSON 保持一致。</li>
 * </ul>
 * </p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "员工登录时传递的数据模型") // Swagger 文档中的数据模型说明
public class EmployeeLoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户名") // Swagger 文档中的字段说明
    private String username;

    @ApiModelProperty("密码") // Swagger 文档中的字段说明
    private String password;
}
