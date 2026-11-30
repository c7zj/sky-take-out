package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 菜品分页查询参数。
 *
 * <p>作用：接收 GET /admin/dish/page 的查询条件，
 * 由 Spring MVC 按同名参数自动绑定。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>page：页码，从 1 开始；</li>
 *   <li>pageSize：每页条数，最大 100；</li>
 *   <li>name：菜品名称关键字，模糊匹配；</li>
 *   <li>categoryId：菜品分类 id，精确匹配；</li>
 *   <li>status：1 启售 / 0 停售，不传查全部。</li>
 * </ul>
 * </p>
 *
 * <p>注意：前端未选择售卖状态时会提交空字符串 status=，
 * Spring 会将其转换为 null，因此这里使用 Integer 而不是 int。</p>
 */
@Data
@ApiModel(description = "菜品分页查询参数")
public class DishPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("页码，默认1")
    private Integer page;

    @ApiModelProperty("每页条数，默认10")
    private Integer pageSize;

    @ApiModelProperty("菜品名称，模糊查询")
    private String name;

    @ApiModelProperty("菜品分类id")
    private Long categoryId;

    @ApiModelProperty("状态 1启售 0停售")
    private Integer status;
}
