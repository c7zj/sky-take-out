package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品实体，对应数据库 dish 表。
 *
 * <p>作用：保存菜品的基本信息，菜品必须挂在一个 type=1 的菜品分类下。
 * 口味信息不在这张表里，而是单独存放在 dish_flavor 表。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>categoryId：关联 category 表的菜品分类 id；</li>
 *   <li>price：售价，使用 BigDecimal 避免浮点精度问题；</li>
 *   <li>image：图片 URL，由 /admin/common/upload 上传后得到；</li>
 *   <li>status：1 启售 / 0 停售，新增菜品默认停售；</li>
 *   <li>createTime / updateTime / createUser / updateUser：由 @AutoFill 切面填充。</li>
 * </ul>
 * </p>
 *
 * <p>注意：该实体不包含口味和分类名称；接口返回统一使用 DishVO。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class Dish implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    /** 菜品分类 id，只能关联 type=1 的分类 */
    private Long categoryId;

    private BigDecimal price;

    /** 图片 URL */
    private String image;

    private String description;

    /** 状态 1:启售 0:停售 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;
}
