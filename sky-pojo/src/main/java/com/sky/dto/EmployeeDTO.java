package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工新增 / 编辑请求参数。
 *
 * <p>作用：接收前端“新增员工”和“编辑员工”两个表单提交的数据，
 * 新增时不需要 id，编辑时 id 必填。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>username / name / phone / sex / idNumber：两个场景都必填；</li>
 *   <li>sex：字符串 "1" 男 / "0" 女，前端会做“男/女”到 "1"/"0" 的转换；</li>
 *   <li>id：编辑时用于定位记录，新增时忽略。</li>
 * </ul>
 * </p>
 *
 * <p>设计决定：该 DTO 故意不接收 password、status、createTime 等字段。
 * 新员工密码由后端统一生成，账号状态只能通过启用/禁用接口修改，
 * 避免前端越权修改。</p>
 *
 * <p>校验：字段格式校验在 EmployeeServiceImpl.validateEmployee 中完成，
 * 这里不引入 Bean Validation，保持依赖简单。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "员工新增/编辑时传递的数据模型") // Swagger 文档中的数据模型说明
public class EmployeeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("员工id（编辑时必填）") // Swagger 文档中的字段说明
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
}
