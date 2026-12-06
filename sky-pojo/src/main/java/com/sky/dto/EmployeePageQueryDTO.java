package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工分页查询参数。
 *
 * <p>作用：接收 GET /admin/employee/page 的查询条件，
 * 由 Spring MVC 按同名参数自动绑定。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>page：页码，从 1 开始，为空或小于 1 时按 1 处理；</li>
 *   <li>pageSize：每页条数，为空或小于 1 时按 10 处理，最大 100；</li>
 *   <li>name：姓名关键字，为空查全部，非空按 like '%name%' 模糊匹配。</li>
 * </ul>
 * </p>
 *
 * <p>注意：Service 中会把规范化后的 page/pageSize 传给 PageHelper，
 * 但不会回写到该 DTO；Mapper 只使用 name 条件。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "员工分页查询参数") // Swagger 文档中的数据模型说明
public class EmployeePageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("姓名，模糊查询") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("页码，默认1") // Swagger 文档中的字段说明
    private Integer page;

    @ApiModelProperty("每页条数，默认10") // Swagger 文档中的字段说明
    private Integer pageSize;
}
