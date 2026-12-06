package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 本地文件上传配置属性。
 *
 * <p>作用：通过 @ConfigurationProperties 绑定 application.yml 中 sky.upload 前缀的配置，
 * 供 CommonController 写入文件、WebMvcConfiguration 映射静态资源使用。</p>
 *
 * <p>字段说明：
 * <ul>
 *   <li>path：本地上传目录，相对于后端启动时的工作目录；</li>
 *   <li>baseUrl：拼接图片访问地址的后端基地址，例如 http://localhost:8080。</li>
 * </ul>
 * </p>
 *
 * <p>注意：这是本机开发用的本地存储方案，生产环境应替换为阿里云 OSS 等对象存储。</p>
 */
@Component // 声明为 Spring 普通 Bean
@ConfigurationProperties(prefix = "sky.upload") // 把 application.yml 中 sky.upload 前缀的配置绑定到本类字段
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
public class UploadProperties {

    /** 本地上传目录 */
    private String path;

    /** 图片访问基地址 */
    private String baseUrl;
}
