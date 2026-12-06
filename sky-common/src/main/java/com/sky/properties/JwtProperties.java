package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性。
 *
 * <p>作用：通过 @ConfigurationProperties 绑定 application.yml 中 sky.jwt 前缀的配置，
 * 把管理端 / 用户端的签名密钥、过期时间和请求头名称注入为 Java 属性。
 * 登录签发令牌和拦截器校验令牌都从这里取值，避免硬编码。</p>
 *
 * <p>字段分组：
 * <ul>
 *   <li>adminSecretKey / adminTtl / adminTokenName：管理端；</li>
 *   <li>userSecretKey / userTtl / userTokenName：用户端。</li>
 * </ul>
 * </p>
 *
 * <p>注意：密钥属于敏感配置，生产环境应放在环境变量或私有配置文件中，
 * 不要提交到公开仓库。</p>
 */
@Component // 声明为 Spring 普通 Bean
@ConfigurationProperties(prefix = "sky.jwt") // 把 application.yml 中 sky.jwt 前缀的配置绑定到本类字段
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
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
