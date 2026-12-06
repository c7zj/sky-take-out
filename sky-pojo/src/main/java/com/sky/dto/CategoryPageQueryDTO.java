package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 分类分页查询参数。
 *
 * <p>作用：接收 GET /admin/category/page 的查询条件，
 * 由 Spring MVC 按同名参数自动绑定。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>page：页码，从 1 开始，为空或小于 1 时按 1 处理；</li>
 *   <li>pageSize：每页条数，为空或小于 1 时按 10 处理，最大 100；</li>
 *   <li>name：分类名称关键字，为空查全部，非空按 like '%name%' 模糊匹配；</li>
 *   <li>type：分类类型，1 菜品分类 / 2 套餐分类，为空查全部。</li>
 * </ul>
 * </p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "分类分页查询参数") // Swagger 文档中的数据模型说明
public class CategoryPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("页码，默认1") // Swagger 文档中的字段说明
    private Integer page;

    @ApiModelProperty("每页条数，默认10") // Swagger 文档中的字段说明
    private Integer pageSize;

    @ApiModelProperty("分类名称，模糊查询") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("类型 1菜品分类 2套餐分类") // Swagger 文档中的字段说明
    private Integer type;
}
