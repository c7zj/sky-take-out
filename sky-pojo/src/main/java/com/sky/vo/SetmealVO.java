package com.sky.vo;

import com.sky.entity.SetmealDish;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 套餐列表 / 详情响应对象。
 *
 * <p>作用：在 Setmeal 实体的基础上增加分类名称和套餐菜品列表，
 * 用于套餐分页列表和编辑回显。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>categoryName：分页 SQL 关联 category 表得到；</li>
 *   <li>setmealDishes：详情接口返回，包含 dishId、name、price、copies；</li>
 *   <li>createTime / updateTime：由 JacksonObjectMapper 统一格式化。</li>
 * </ul>
 * </p>
 *
 * <p>注意：分页查询只返回套餐主表字段，不返回 setmealDishes；
 * 只有 GET /admin/setmeal/{id} 会填充菜品列表。</p>
 */
@Data
@ApiModel(description = "套餐列表/详情返回的数据格式")
public class SetmealVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键值")
    private Long id;

    @ApiModelProperty("套餐分类id")
    private Long categoryId;

    @ApiModelProperty("套餐分类名称")
    private String categoryName;

    @ApiModelProperty("套餐名称")
    private String name;

    @ApiModelProperty("套餐价格")
    private BigDecimal price;

    @ApiModelProperty("状态 1启售 0停售")
    private Integer status;

    @ApiModelProperty("描述信息")
    private String description;

    @ApiModelProperty("图片 URL")
    private String image;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("最后修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("套餐包含的菜品")
    private List<SetmealDish> setmealDishes;
}
