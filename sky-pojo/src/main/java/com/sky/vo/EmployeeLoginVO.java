package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 员工登录成功后的响应数据。
 *
 * <p>作用：返回员工 id、用户名、姓名和 JWT 令牌。
 * 前端拿到 token 后放入请求头 token 中，后续 /admin/** 接口由
 * JwtTokenAdminInterceptor 校验。</p>
 *
 * <p>注意：
 * <ul>
 *   <li>这里不返回密码；</li>
 *   <li>userName 字段名与数据库 username 不同，是前端约定的命名；</li>
 *   <li>token 属于敏感信息，不要打印到日志或写入 URL。</li>
 * </ul>
 * </p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
@ApiModel(description = "员工登录返回的数据格式") // Swagger 文档中的数据模型说明
public class EmployeeLoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键值") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("用户名") // Swagger 文档中的字段说明
    private String userName;

    @ApiModelProperty("姓名") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("jwt 令牌") // Swagger 文档中的字段说明
    private String token;
}
