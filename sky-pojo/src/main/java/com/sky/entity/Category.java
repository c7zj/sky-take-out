package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分类实体，对应数据库 category 表。
 *
 * <p>作用：菜品分类和套餐分类共用同一张表，通过 type 区分：
 * 1 菜品分类，2 套餐分类。菜品、套餐都要挂在对应分类下。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>type：分类类型，只能为 1 或 2；</li>
 *   <li>name：分类名称，同一类型下不允许重复；</li>
 *   <li>sort：排序值，越小越靠前；</li>
 *   <li>status：1 启用 / 0 禁用，对应 StatusConstant；</li>
 *   <li>createTime / updateTime / createUser / updateUser：由 @AutoFill 切面填充。</li>
 * </ul>
 * </p>
 *
 * <p>注意：分类没有密码等敏感字段，因此分页和列表接口可以直接返回该实体，
 * 不额外定义 VO；如果后续增加内部字段，再引入 CategoryVO。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /** 类型 1:菜品分类 2:套餐分类 */
    private Integer type;

    private String name;

    /** 排序，越小越靠前 */
    private Integer sort;

    /** 状态 1:启用 0:禁用 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;
}
