package com.sky.config;

import com.sky.interceptor.JwtTokenAdminInterceptor;
import com.sky.interceptor.JwtTokenUserInterceptor;
import com.sky.json.JacksonObjectMapper;
import com.sky.properties.UploadProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import java.nio.file.Paths;
import java.util.List;

/**
 * Web 层配置。
 *
 * <p>作用：继承 WebMvcConfigurationSupport，集中配置 MVC 相关组件：</p>
 * <ul>
 *   <li>JWT 拦截器：/admin/** 和管理端登录放行规则、/user/** 和用户端登录/店铺状态放行规则；</li>
 *   <li>消息转换器：使用 JacksonObjectMapper 统一日期时间格式；</li>
 *   <li>静态资源：Knife4j 接口文档页面、本地上传图片目录；</li>
 *   <li>Swagger 分组：管理端和用户端各一个 Docket。</li>
 * </ul>
 *
 * <p>注意：拦截器的 excludePathPatterns 必须与真实接口路径一致。
 * 前端 /api/employee/login 经 nginx 改写后是 /admin/employee/login，
 * 所以这里放行的是后者。</p>
 */
@Configuration // 声明为 Spring 配置类
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class WebMvcConfiguration extends WebMvcConfigurationSupport {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private UploadProperties uploadProperties;

    /**
     * 注册自定义拦截器
     * <p>
     * 注意：这里的放行路径要和实际 Controller 的映射保持一致。
     * 前端 /api/employee/login 经 nginx 转成 /admin/employee/login，所以放行的是后者。
     */
    @Override // 重写父类 / 接口中的方法
    protected void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");

        // 管理端：除登录接口外，/admin/** 都需要携带 token
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");

        // 用户端：登录和店铺状态接口放行，其余 /user/** 需要 token
        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns("/user/user/login", "/user/shop/status");
    }

    /**
     * 扩展消息转换器：使用项目统一的日期时间格式
     */
    @Override // 重写父类 / 接口中的方法
    protected void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("开始扩展消息转换器...");
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(new JacksonObjectMapper());
        // 放在最前面，优先使用
        converters.add(0, converter);
    }

    /**
     * 静态资源映射：Knife4j 接口文档页面 + 本地上传图片目录。
     * <p>
     * 上传目录来自 sky.upload.path，CommonController 把文件写到该目录，
     * 这里把 /uploads/** 映射过去，浏览器才能通过 URL 访问图片。
     */
    @Override // 重写父类 / 接口中的方法
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");

        String uploadLocation = Paths.get(uploadProperties.getPath())
                .toAbsolutePath().normalize().toUri().toString();
        if (!uploadLocation.endsWith("/")) {
            uploadLocation += "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadLocation);
    }

    /**
     * 管理端接口文档分组
     */
    @Bean // 注册管理端 Swagger 文档 Docket Bean
    public Docket docketAdmin() {
        ApiInfo apiInfo = new ApiInfoBuilder()
                .title("校园预约自取外卖系统接口文档")
                .version("1.0")
                .description("管理端接口文档")
                .build();
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("管理端接口")
                .apiInfo(apiInfo)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.admin"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 用户端接口文档分组
     */
    @Bean // 注册用户端 Swagger 文档 Docket Bean
    public Docket docketUser() {
        ApiInfo apiInfo = new ApiInfoBuilder()
                .title("校园预约自取外卖系统接口文档")
                .version("1.0")
                .description("用户端接口文档")
                .build();
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("用户端接口")
                .apiInfo(apiInfo)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.sky.controller.user"))
                .paths(PathSelectors.any())
                .build();
    }
}
