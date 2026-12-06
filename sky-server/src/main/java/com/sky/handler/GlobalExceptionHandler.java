package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 全局异常处理器。
 *
 * <p>作用：把 Service 主动抛出的业务异常和数据库约束异常统一转换成 Result，
 * 避免异常堆栈直接返回前端，也避免每个 Controller 重复写 try-catch。</p>
 *
 * <p>处理范围：
 * <ol>
 *   <li>BaseException：业务校验失败，返回 ex.getMessage()；</li>
 *   <li>SQLIntegrityConstraintViolationException / DuplicateKeyException：
 *       唯一索引冲突（如用户名重复），从 “Duplicate entry 'xxx'” 中提取冲突值，
 *       返回 “xxx已存在”；</li>
 *   <li>MaxUploadSizeExceededException：上传文件超过 Spring 限制，返回友好提示；</li>
 *   <li>其他未处理异常仍交给 Spring Boot 默认机制。</li>
 * </ol>
 * </p>
 *
 * <p>注意：业务异常仍返回 HTTP 200，前端靠 code = 0 判断失败；
 * 只有未登录 / 令牌失效才是 HTTP 401。</p>
 */
@RestControllerAdvice // 全局异常处理：统一捕获 Controller 抛出的异常
@Slf4j // Lombok：生成 SLF4J 的 log 日志对象
public class GlobalExceptionHandler {

    /** 匹配 "Duplicate entry 'admin' for key ..." 中的冲突值 */
    private static final Pattern DUPLICATE_ENTRY_PATTERN = Pattern.compile("Duplicate entry '([^']+)'");

    /**
     * 业务异常：Service 层主动 throw new BaseException("...") 时走这里
     */
    @ExceptionHandler(BaseException.class) // 捕获项目自定义业务异常
    public Result<String> exceptionHandler(BaseException ex) {
        log.error("业务异常：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 数据库唯一约束冲突（JDBC 原始异常）
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class) // 捕获 SQL 完整性约束冲突的异常
    public Result<String> exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        return duplicateKeyResult(ex.getMessage());
    }

    /**
     * 数据库唯一约束冲突（Spring 翻译后的异常）
     * <p>
     * MyBatis-Spring 通常会把 SQLIntegrityConstraintViolationException 包装成
     * DuplicateKeyException，所以两个都要接住。
     */
    @ExceptionHandler(DuplicateKeyException.class) // 捕获唯一键冲突（重复数据）的异常
    public Result<String> exceptionHandler(DuplicateKeyException ex) {
        return duplicateKeyResult(ex.getMostSpecificCause().getMessage());
    }

    /**
     * 上传文件超过 multipart 限制时，Spring 会在进入 Controller 前抛异常，
     * 这里统一转成业务提示。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class) // 捕获上传文件超过大小限制的异常
    public Result<String> exceptionHandler(MaxUploadSizeExceededException ex) {
        log.error("上传文件过大：{}", ex.getMessage());
        return Result.error(MessageConstant.UPLOAD_FILE_TOO_LARGE);
    }

    private Result<String> duplicateKeyResult(String message) {
        log.error("唯一约束冲突：{}", message);
        if (message != null && message.contains("Duplicate entry")) {
            Matcher matcher = DUPLICATE_ENTRY_PATTERN.matcher(message);
            if (matcher.find()) {
                return Result.error(matcher.group(1) + MessageConstant.ALREADY_EXISTS);
            }
        }
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
