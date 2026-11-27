package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性，对应 application.yml 中的 sky.jwt
 */
@Component
@ConfigurationProperties(prefix = "sky.jwt")
@Data
public class JwtProperties {

    /** 管理端 JWT 签名密钥 */
    private String adminSecretKey;

    /** 管理端 JWT 过期时间（毫秒） */
    private long adminTtl;

    /** 管理端令牌名称 */
    private String adminTokenName;

    /** 用户端 JWT 签名密钥 */
    private String userSecretKey;

    /** 用户端 JWT 过期时间（毫秒） */
    private long userTtl;

    /** 用户端令牌名称 */
    private String userTokenName;
}
