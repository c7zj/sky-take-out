package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐实体，对应数据库 setmeal 表。
 *
 * <p>作用：保存套餐基本信息，套餐必须挂在一个 type=2 的套餐分类下。
 * 套餐包含的菜品不在这张表里，而是通过 setmeal_dish 关系表维护。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>categoryId：关联 category 表的套餐分类 id；</li>
 *   <li>price：套餐价，使用 BigDecimal；</li>
 *   <li>status：1 启售 / 0 停售，新增套餐默认停售；</li>
 *   <li>createTime / updateTime / createUser / updateUser：由 @AutoFill 切面填充。</li>
 * </ul>
 * </p>
 *
 * <p>注意：该实体不包含分类名称和菜品列表；管理端接口返回统一使用 SetmealVO。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class Setmeal implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 套餐分类 id，只能关联 type=2 的分类 */
    private Long categoryId;

    private String name;

    private BigDecimal price;

    /** 状态 1:启售 0:停售 */
    private Integer status;

    private String description;

    /** 图片 URL */
    private String image;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;
}
