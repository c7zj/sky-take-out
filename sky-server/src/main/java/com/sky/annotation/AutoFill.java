package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 公共字段自动填充注解。
 *
 * <p>作用：标注在 Mapper 的 insert / update 方法上，告诉 AutoFillAspect
 * 本次操作类型，从而决定填充哪些公共字段。</p>
 *
 * <p>用法：{@code @AutoFill(OperationType.INSERT)} 或
 * {@code @AutoFill(OperationType.UPDATE)}。</p>
 *
 * <p>约束：
 * <ul>
 *   <li>切面只处理 com.sky.mapper 包下带该注解的方法；</li>
 *   <li>被填充的对象必须是方法的第一个参数；</li>
 *   <li>对象需要有对应的 setter，否则切面会安静跳过该字段。</li>
 * </ul>
 * </p>
 */
@Target(ElementType.METHOD) // 元注解：限定该注解可以标注的位置
@Retention(RetentionPolicy.RUNTIME) // 元注解：限定注解的保留策略
public @interface AutoFill {

    /**
     * 数据库操作类型：INSERT / UPDATE
     */
    OperationType value();
}
