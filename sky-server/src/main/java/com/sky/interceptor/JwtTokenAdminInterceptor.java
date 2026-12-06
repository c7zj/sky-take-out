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
 * 管理端 JWT 校验拦截器。
 *
 * <p>作用：拦截 /admin/** 请求（登录接口除外），从请求头 token 中解析 JWT，
 * 校验签名和有效期，并把员工 id 写入 BaseContext，供 Service 和 AutoFillAspect 使用。</p>
 *
 * <p>流程：判断 HandlerMethod -> 取 token -> parseJWT -> 取 empId -> 放行。
 * 任一步失败返回 HTTP 401，前端收到后跳转登录页。</p>
 *
 * <p>注意：
 * <ul>
 *   <li>afterCompletion 必须清理 ThreadLocal，避免线程复用串数据；</li>
 *   <li>当前实现会打印完整 token，生产环境建议只打印用户 id 或脱敏令牌。</li>
 * </ul>
 * </p>
 */
@Component // 声明为 Spring 普通 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired // Spring 容器按类型自动注入依赖 Bean
    private JwtProperties jwtProperties;

    /**
     * 校验请求头中的管理端令牌，校验通过后把员工 id 放入 ThreadLocal
     */
    @Override // 重写父类 / 接口中的方法
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只拦截 Controller 方法，静态资源等直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 1. 从请求头中获取令牌（前端固定用 token 头）
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        // 2. 校验令牌
        try {
            log.info("管理端 jwt 校验：{}", token);
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            BaseContext.setCurrentId(empId);
            // 3. 通过，放行
            return true;
        } catch (Exception ex) {
            // 4. 不通过，返回 401，前端收到后跳转登录页
            log.warn("管理端 jwt 校验失败：{}", ex.getMessage());
            response.setStatus(401);
            return false;
        }
    }

    /**
     * 请求结束后清理 ThreadLocal，避免线程复用导致数据串用
     */
    @Override // 重写父类 / 接口中的方法
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.removeCurrentId();
    }
}
