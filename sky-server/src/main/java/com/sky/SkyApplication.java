package com.sky;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 项目启动类。
 *
 * <p>作用：Spring Boot 应用入口。启动时扫描 com.sky 包及其子包，
 * 加载 Controller、Service、Mapper、配置类、拦截器和切面。</p>
 *
 * <p>@EnableTransactionManagement 开启注解方式的事务管理，
 * 后续涉及多表写入的 Service 方法可以加 @Transactional 保证一致性。</p>
 *
 * <p>启动后默认读取 application.yml，并按 spring.profiles.active
 * 叠加 application-dev.yml、application-local.yml。</p>
 */
@SpringBootApplication
@EnableTransactionManagement // 开启注解方式的事务管理
@Slf4j
public class SkyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkyApplication.class, args);
        log.info("server started");
    }
}
