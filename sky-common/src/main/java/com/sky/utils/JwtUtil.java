package com.sky.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类（HS256 对称签名）。
 *
 * <p>作用：提供令牌生成和解析两个静态方法。
 * 登录成功后由 Service 调用 createJWT 签发令牌；拦截器调用 parseJWT
 * 校验签名和有效期，并取出载荷中的用户 id。</p>
 *
 * <p>使用约定：
 * <ul>
 *   <li>密钥和过期时间来自 JwtProperties，不要写死在业务代码里；</li>
 *   <li>令牌被篡改、格式错误或已过期时，parseJWT 会抛出异常；</li>
 *   <li>拦截器捕获异常后返回 HTTP 401，业务层不需要处理 JWT 细节。</li>
 * </ul>
 * </p>
 *
 * <p>注意：HS256 是对称算法，签名密钥不能下发到前端。</p>
 */
public class JwtUtil {

    /**
     * 生成 JWT
     *
     * @param secretKey 签名密钥
     * @param ttlMillis 有效期（毫秒）
     * @param claims    载荷
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .signWith(signatureAlgorithm, secretKey.getBytes(StandardCharsets.UTF_8))
                .setExpiration(exp);

        return builder.compact();
    }

    /**
     * 解析 JWT
     *
     * @param secretKey 签名密钥
     * @param token     令牌
     */
    public static Claims parseJWT(String secretKey, String token) {
        return Jwts.parser()
                .setSigningKey(secretKey.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(token)
                .getBody();
    }
}
