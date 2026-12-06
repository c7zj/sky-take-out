package com.sky.dto;

import com.sky.entity.SetmealDish;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 套餐新增 / 编辑请求参数。
 *
 * <p>作用：接收前端套餐表单提交的数据。新增时没有 id，编辑时 id 必填。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>name：套餐名称，2-20 个字符；</li>
 *   <li>categoryId：套餐分类 id，必须是 type=2 的分类；</li>
 *   <li>price：套餐价，大于 0，最多两位小数；</li>
 *   <li>image：图片 URL；</li>
 *   <li>description：描述，最长 200 字；</li>
 *   <li>status：1 启售 / 0 停售；新增时前端默认传 0；</li>
 *   <li>setmealDishes：套餐包含的菜品及份数。</li>
 * </ul>
 * </p>
 *
 * <p>注意：前端还会提交 idType、dishList、code 等字段，后端 DTO 不接收，
 * JacksonObjectMapper 已关闭“未知字段报错”，会被安全忽略。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "套餐新增/编辑时传递的数据模型") // Swagger 文档中的数据模型说明
public class SetmealDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("套餐id（编辑时必填）") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("套餐分类id") // Swagger 文档中的字段说明
    private Long categoryId;

    @ApiModelProperty("套餐名称") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("套餐价格") // Swagger 文档中的字段说明
    private BigDecimal price;

    @ApiModelProperty("状态 1启售 0停售") // Swagger 文档中的字段说明
    private Integer status;

    @ApiModelProperty("描述信息") // Swagger 文档中的字段说明
    private String description;

    @ApiModelProperty("图片 URL") // Swagger 文档中的字段说明
    private String image;

    @ApiModelProperty("套餐包含的菜品") // Swagger 文档中的字段说明
    private List<SetmealDish> setmealDishes;
}
