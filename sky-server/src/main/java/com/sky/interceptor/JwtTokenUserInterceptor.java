package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户端 JWT 校验拦截器。
 *
 * <p>作用：拦截 /user/** 请求（登录和店铺状态接口除外），从请求头 authentication
 * 中解析 JWT，校验通过后把用户 id 写入 BaseContext，供用户端业务使用。</p>
 *
 * <p>与管理端拦截器的区别：
 * <ul>
 *   <li>请求头名称不同：authentication；</li>
 *   <li>签名密钥不同：userSecretKey；</li>
 *   <li>载荷 key 不同：USER_ID。</li>
 * </ul>
 * </p>
 *
 * <p>注意：校验失败返回 HTTP 401；afterCompletion 中必须清理 ThreadLocal。</p>
 */
@Component // 声明为 Spring 普通 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class JwtTokenUserInterceptor implements HandlerInterceptor {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private JwtProperties jwtProperties;

    /**
     * 校验请求头中的用户端令牌，校验通过后把用户 id 放入 ThreadLocal
     */
    @Override // 重写父类 / 接口中的方法
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只拦截 Controller 方法，静态资源等直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 用户端令牌头名称：authentication
        String token = request.getHeader(jwtProperties.getUserTokenName());

        try {
            log.info("用户端 jwt 校验：{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());
            BaseContext.setCurrentId(userId);
            return true;
        } catch (Exception ex) {
            log.warn("用户端 jwt 校验失败：{}", ex.getMessage());
            response.setStatus(401);
            return false;
        }
    }

    @Override // 重写父类 / 接口中的方法
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.removeCurrentId();
    }
}
