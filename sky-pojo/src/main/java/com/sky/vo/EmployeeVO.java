package com.sky.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工列表 / 详情响应对象。
 *
 * <p>作用：把 Employee 实体转换成可以安全返回给前端的数据，
 * 用于分页列表和编辑回显。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>id / username / name / phone / sex / idNumber：基本信息；</li>
 *   <li>status：1 启用 / 0 禁用；</li>
 *   <li>createTime / updateTime：由 JacksonObjectMapper 统一格式化为
 *       yyyy-MM-dd HH:mm。</li>
 * </ul>
 * </p>
 *
 * <p>关键点：这个类故意不包含 password。
 * 实体 Employee 带有 MD5 密码，任何对外接口都应先转成 EmployeeVO。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "员工列表/详情返回的数据格式") // Swagger 文档中的数据模型说明
public class EmployeeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键值") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("登录账号") // Swagger 文档中的字段说明
    private String username;

    @ApiModelProperty("姓名") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("手机号") // Swagger 文档中的字段说明
    private String phone;

    @ApiModelProperty("性别 1男 0女") // Swagger 文档中的字段说明
    private String sex;

    @ApiModelProperty("身份证号") // Swagger 文档中的字段说明
    private String idNumber;

    @ApiModelProperty("状态 1启用 0禁用") // Swagger 文档中的字段说明
    private Integer status;

    @ApiModelProperty("创建时间") // Swagger 文档中的字段说明
    private LocalDateTime createTime;

    @ApiModelProperty("最后修改时间") // Swagger 文档中的字段说明
    private LocalDateTime updateTime;
}
