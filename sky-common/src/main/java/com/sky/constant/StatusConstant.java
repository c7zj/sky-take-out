package com.sky.constant;

/**
 * 通用启用 / 禁用状态常量。
 *
 * <p>作用：统一员工账号、菜品、套餐、店铺等业务的状态值，避免代码里出现魔法数字。
 * 1 表示启用，0 表示禁用，与数据库中的 status 字段保持一致。</p>
 *
 * <p>注意：数据库字段是 int，前端传参时也按 0 / 1 传递；
 * 判断时使用 {@link Integer#equals(Object)} 而不是 ==，避免拆箱空指针。</p>
 */
public class StatusConstant {

    /** 启用 */
    public static final Integer ENABLE = 1;

    /** 禁用 */
    public static final Integer DISABLE = 0;
}
