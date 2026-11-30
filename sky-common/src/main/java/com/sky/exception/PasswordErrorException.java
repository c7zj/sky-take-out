package com.sky.exception;

/**
 * 密码错误异常。
 *
 * <p>作用：登录时密码为空，或 MD5 比对结果与数据库不一致时抛出，
 * 由 GlobalExceptionHandler 统一处理并提示“密码错误”。</p>
 *
 * <p>注意：异常信息中不要包含用户输入的密码或数据库中的密码摘要。</p>
 */
public class PasswordErrorException extends BaseException {

    public PasswordErrorException() {
    }

    public PasswordErrorException(String msg) {
        super(msg);
    }
}
