package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 分类新增 / 编辑请求参数。
 *
 * <p>作用：接收前端“新增分类”和“修改分类”表单提交的数据。
 * 新增时不需要 id，编辑时 id 必填。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>name：分类名称，必填，最长 32 个字符；</li>
 *   <li>type：分类类型，1 菜品分类 / 2 套餐分类；新增必填，编辑时前端不传，沿用原类型；</li>
 *   <li>sort：排序值，可不传，新增时默认 0，越小越靠前；</li>
 *   <li>id：编辑时用于定位记录，新增时忽略。</li>
 * </ul>
 * </p>
 *
 * <p>设计决定：该 DTO 不接收 status。新增默认启用，启用/禁用只能走专用接口，
 * 避免前端在编辑表单里随意修改状态。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "分类新增/编辑时传递的数据模型") // Swagger 文档中的数据模型说明
public class CategoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("分类id（编辑时必填）") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("类型 1菜品分类 2套餐分类") // Swagger 文档中的字段说明
    private Integer type;

    @ApiModelProperty("分类名称") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("排序，越小越靠前") // Swagger 文档中的字段说明
    private Integer sort;
}
