package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 套餐-菜品关系实体，对应数据库 setmeal_dish 表。
 *
 * <p>作用：一个套餐可以包含多个菜品，每个菜品还要记录份数 copies。
 * name 和 price 是加入套餐时的快照，避免菜品后续改名/调价影响历史套餐展示。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>setmealId：套餐 id；</li>
 *   <li>dishId：菜品 id；</li>
 *   <li>name / price：菜品名称和价格快照；</li>
 *   <li>copies：该套餐包含几份该菜品。</li>
 * </ul>
 * </p>
 *
 * <p>注意：新增/编辑套餐时，后端根据 dishId 重新查询菜品并写入 name/price，
 * 不直接信任前端传来的快照值。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class SetmealDish implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long setmealId;

    private Long dishId;

    /** 菜品名称快照 */
    private String name;

    /** 菜品价格快照 */
    private BigDecimal price;

    /** 份数 */
    private Integer copies;
}
