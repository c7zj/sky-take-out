package com.sky.dto;

import com.sky.entity.DishFlavor;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品新增 / 编辑请求参数。
 *
 * <p>作用：接收前端菜品表单提交的数据。新增时没有 id，编辑时 id 必填。</p>
 *
 * <p>字段约定：
 * <ul>
 *   <li>name：菜品名称，2-20 个字符；</li>
 *   <li>categoryId：菜品分类 id，必须是 type=1 的分类；</li>
 *   <li>price：售价，大于 0，最多两位小数；</li>
 *   <li>image：图片 URL，由 /admin/common/upload 返回；</li>
 *   <li>description：描述，最长 200 字，可为空；</li>
 *   <li>status：1 启售 / 0 停售；新增时前端默认传 0；</li>
 *   <li>flavors：口味列表，value 是 JSON 数组字符串。</li>
 * </ul>
 * </p>
 *
 * <p>注意：前端还会提交一个空的 code 字段，后端 DTO 不接收，
 * JacksonObjectMapper 已关闭“未知字段报错”，因此会被安全忽略。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@ApiModel(description = "菜品新增/编辑时传递的数据模型") // Swagger 文档中的数据模型说明
public class DishDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("菜品id（编辑时必填）") // Swagger 文档中的字段说明
    private Long id;

    @ApiModelProperty("菜品名称") // Swagger 文档中的字段说明
    private String name;

    @ApiModelProperty("菜品分类id") // Swagger 文档中的字段说明
    private Long categoryId;

    @ApiModelProperty("菜品价格") // Swagger 文档中的字段说明
    private BigDecimal price;

    @ApiModelProperty("图片 URL") // Swagger 文档中的字段说明
    private String image;

    @ApiModelProperty("描述信息") // Swagger 文档中的字段说明
    private String description;

    @ApiModelProperty("状态 1启售 0停售") // Swagger 文档中的字段说明
    private Integer status;

    @ApiModelProperty("口味列表") // Swagger 文档中的字段说明
    private List<DishFlavor> flavors;
}
