package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 菜品口味实体，对应数据库 dish_flavor 表。
 *
 * <p>作用：一个菜品可以有多个口味维度，例如“温度”“甜度”“辣度”。
 * 每个维度对应一条记录，value 保存该维度的可选项。</p>
 *
 * <p>value 格式：JSON 数组字符串，例如 {@code ["热饮","常温","去冰"]}。
 * 前端在详情回显时会 JSON.parse 成数组，编辑提交时再 JSON.stringify 回来，
 * 后端不需要解析，按字符串原样存储即可。</p>
 *
 * <p>注意：dish_flavor 没有公共审计字段；更新菜品口味时采用
 * “先按 dishId 删除旧记录，再批量插入新记录”的方式。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
@Builder // Lombok：生成链式 Builder 构建器
@NoArgsConstructor // Lombok：生成无参构造方法
@AllArgsConstructor // Lombok：生成全参构造方法
public class DishFlavor implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long dishId;

    /** 口味名称，例如 温度、甜度、辣度 */
    private String name;

    /** 口味值，JSON 数组字符串 */
    private String value;
}
