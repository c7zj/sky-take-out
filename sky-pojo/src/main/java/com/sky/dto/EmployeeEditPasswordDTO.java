package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工修改密码请求参数。
 *
 * <p>作用：接收管理端“修改密码”弹窗提交的数据，用于校验原始密码并设置新密码。
 * 当前登录员工 id 不从前端传入，由后端从 BaseContext 中获取，避免越权修改他人密码。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>oldPassword：当前登录员工的原始密码，后端做 MD5 后与数据库比对；</li>
 *   <li>newPassword：新密码，要求 6-20 位字母或数字；</li>
 *   <li>affirmPassword：确认新密码，必须与 newPassword 完全一致。</li>
 * </ul>
 * </p>
 *
 * <p>注意：前端打包产物中的字段名是 affirmPassword（不是 confirmPassword），
 * 这里必须保持一致，否则确认密码校验会被绕过。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "员工修改密码时传递的数据模型") // Swagger 文档中的数据模型说明
public class EmployeeEditPasswordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("原始密码") // Swagger 文档中的字段说明
    private String oldPassword;

    @ApiModelProperty("新密码") // Swagger 文档中的字段说明
    private String newPassword;

    @ApiModelProperty("确认新密码") // Swagger 文档中的字段说明
    private String affirmPassword;
}
