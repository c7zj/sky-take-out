package com.sky.enumeration;

/**
 * 数据库操作类型枚举。
 *
 * <p>作用：配合自定义注解 AutoFill 使用，告诉自动填充切面当前是新增还是更新，
 * 从而决定填充哪些公共字段：</p>
 *
 * <ul>
 *   <li>INSERT：填充 create_time、update_time、create_user、update_user；</li>
 *   <li>UPDATE：只填充 update_time、update_user。</li>
 * </ul>
 *
 * <p>注意：新增其他操作类型时，AutoFillAspect 中也要同步增加对应的填充分支。</p>
 */
public enum OperationType {

    /** 更新操作 */
    UPDATE,

    /** 插入操作 */
    INSERT
}
