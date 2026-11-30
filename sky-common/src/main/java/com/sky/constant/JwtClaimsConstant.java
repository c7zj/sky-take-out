package com.sky.constant;

/**
 * JWT 载荷（claims）中的字段名常量。
 *
 * <p>作用：统一管理写入 JWT 的 key，避免签发端和校验端使用不一致的字符串。
 * 管理员登录写入 EMP_ID，用户端登录写入 USER_ID，对应拦截器解析时读取同名 key。</p>
 *
 * <p>注意：这些字符串会进入令牌内容；修改后，已经签发出去的旧令牌将无法被
 * 正确解析，通常需要让用户重新登录。</p>
 */
public class JwtClaimsConstant {

    public static final String EMP_ID = "empId";
    public static final String USER_ID = "userId";
}
