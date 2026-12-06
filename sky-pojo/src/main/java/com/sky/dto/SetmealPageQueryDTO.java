package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 套餐分页查询参数。
 *
 * <p>作用：接收 GET /admin/setmeal/page 的查询条件，
 * 由 Spring MVC 按同名参数自动绑定。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>page：页码，从 1 开始；</li>
 *   <li>pageSize：每页条数，最大 100；</li>
 *   <li>name：套餐名称关键字，模糊匹配；</li>
 *   <li>categoryId：套餐分类 id，精确匹配；</li>
 *   <li>status：1 启售 / 0 停售，不传查全部。</li>
 * </ul>
 * </p>
 *
 * <p>注意：前端未选择售卖状态时会提交空字符串 status=，
 * Spring 会将其转换为 null，因此这里使用 Integer。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "套餐分页查询参数") // Swagger 文档中的数据模型说明
public class SetmealPageQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("页码，默认1") // Swagger 文档中的字段说明
    private Integer page;

    @ApiModelProperty("每页条数，默认10") // Swagger 文档中的字段说明
    private Integer pageSize;

    @ApiModelProperty("套餐名称，模糊查询") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("套餐分类id") // Swagger 文档中的字段说明
    private Long categoryId;

    @ApiModelProperty("状态 1启售 0停售") // Swagger 文档中的字段说明
    private Integer status;
}
