package com.sky.vo;

import com.sky.entity.DishFlavor;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜品列表 / 详情响应对象。
 *
 * <p>作用：在 Dish 实体的基础上增加分类名称和口味列表，
 * 用于菜品分页列表和编辑回显。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>categoryName：分页 SQL 关联 category 表得到；</li>
 *   <li>flavors：详情接口返回，value 仍然是 JSON 数组字符串；</li>
 *   <li>createTime / updateTime：由 JacksonObjectMapper 统一格式化。</li>
 * </ul>
 * </p>
 *
 * <p>注意：分页查询不会返回 flavors，前端列表页也不需要；
 * 只有 GET /admin/dish/{id} 会填充 flavors。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "菜品列表/详情返回的数据格式") // Swagger 文档中的数据模型说明
public class DishVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键值") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("菜品名称") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("菜品分类id") // Swagger 文档中的字段说明
    private Long categoryId;

    @ApiModelProperty("菜品分类名称") // Swagger 文档中的字段说明
    private String categoryName;

    @ApiModelProperty("菜品价格") // Swagger 文档中的字段说明
    private BigDecimal price;

    @ApiModelProperty("图片 URL") // Swagger 文档中的字段说明
    private String image;

    @ApiModelProperty("描述信息") // Swagger 文档中的字段说明
    private String description;

    @ApiModelProperty("状态 1启售 0停售") // Swagger 文档中的字段说明
    private Integer status;

    @ApiModelProperty("创建时间") // Swagger 文档中的字段说明
    private LocalDateTime createTime;

    @ApiModelProperty("最后修改时间") // Swagger 文档中的字段说明
    private LocalDateTime updateTime;

    @ApiModelProperty("口味列表") // Swagger 文档中的字段说明
    private List<DishFlavor> flavors;
}
