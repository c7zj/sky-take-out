package com.sky.context;

/**
 * 当前登录用户上下文（基于 ThreadLocal）。
 *
 * <p>作用：在 Controller 之后的 Service、Mapper 切面等层获取当前请求的登录用户 id，
 * 避免把 userId 作为方法参数一层层往下传。</p>
 *
 * <p>写入：JwtTokenAdminInterceptor / JwtTokenUserInterceptor 校验令牌通过后写入。
 * 读取：业务代码调用 getCurrentId()；AutoFillAspect 用它填充 create_user / update_user。
 * 清理：拦截器 afterCompletion 中必须调用 removeCurrentId()，
 * 否则 Tomcat 线程池复用线程时会把上一个请求的用户 id 串到下一个请求。</p>
 *
 * <p>注意：管理端和用户端共用同一个 ThreadLocal，但同一次请求只会走其中一个拦截器。</p>
 */
public class BaseContext {

    private static final ThreadLocal<Long> THREAD_LOCAL = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        THREAD_LOCAL.set(id);
    }

    public static Long getCurrentId() {
        return THREAD_LOCAL.get();
    }

    public static void removeCurrentId() {
        THREAD_LOCAL.remove();
    }
}
