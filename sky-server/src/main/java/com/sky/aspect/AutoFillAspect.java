package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 公共字段自动填充切面。
 *
 * <p>作用：在带 @AutoFill 的 Mapper 方法执行前，通过反射给第一个参数对象填充
 * create_time / update_time / create_user / update_user，
 * 业务代码无需在每个 insert / update 中重复赋值。</p>
 *
 * <p>填充规则：
 * <ul>
 *   <li>INSERT：四个公共字段都填充；</li>
 *   <li>UPDATE：只填充 update_time / update_user；</li>
 *   <li>当前用户 id 从 BaseContext 获取，未登录场景为 null 时跳过用户字段。</li>
 * </ul>
 * </p>
 *
 * <p>注意：切入点当前是 com.sky.mapper.*，只匹配该包下的直接方法。
 * 如果以后把 Mapper 拆到子包，需要改成 com.sky.mapper..*。</p>
 */
@Aspect // 声明为 AOP 切面类
@Component // 声明为 Spring 普通 Bean
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
@SuppressWarnings("unused") // 抑制编译器警告
public class AutoFillAspect {

    /**
     * 切入点：com.sky.mapper 包下带 @AutoFill 注解的方法
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)") // 定义可复用的切入点表达式
    public void autoFillPointCut() {
    }

    @Before("autoFillPointCut()") // 前置通知：在目标方法执行前执行
    public void autoFill(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        if (autoFill == null) {
            return;
        }

        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0 || args[0] == null) {
            return;
        }

        Object entity = args[0];
        OperationType operationType = autoFill.value();
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        if (operationType == OperationType.INSERT) {
            setField(entity, "setCreateTime", LocalDateTime.class, now);
            setField(entity, "setUpdateTime", LocalDateTime.class, now);
            if (currentId != null) {
                setField(entity, "setCreateUser", Long.class, currentId);
                setField(entity, "setUpdateUser", Long.class, currentId);
            }
        } else if (operationType == OperationType.UPDATE) {
            setField(entity, "setUpdateTime", LocalDateTime.class, now);
            if (currentId != null) {
                setField(entity, "setUpdateUser", Long.class, currentId);
            }
        }

        log.debug("公共字段自动填充完成：type={}, entity={}", operationType, entity.getClass().getSimpleName());
    }

    /**
     * 通过反射调用 setter；实体没有公共字段时安静跳过
     */
    private void setField(Object target, String setterName, Class<?> parameterType, Object value) {
        try {
            Method setter = target.getClass().getMethod(setterName, parameterType);
            setter.invoke(target, value);
        } catch (NoSuchMethodException e) {
            log.debug("{} 不存在 {}，跳过自动填充", target.getClass().getSimpleName(), setterName);
        } catch (Exception e) {
            throw new RuntimeException("公共字段自动填充失败：" + setterName, e);
        }
    }
}
