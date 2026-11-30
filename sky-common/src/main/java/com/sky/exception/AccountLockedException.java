package com.sky.exception;

/**
 * 账号被锁定异常。
 *
 * <p>作用：登录时发现员工 status = 0（禁用）时抛出，
 * 由 GlobalExceptionHandler 统一处理并提示“账号被锁定”。</p>
 *
 * <p>之所以单独建类而不是直接抛 BaseException，是为了在日志和后续扩展中
 * 能区分“账号状态问题”和“密码错误 / 账号不存在”。</p>
 */
public class AccountLockedException extends BaseException {

    public AccountLockedException() {
    }

    public AccountLockedException(String msg) {
        super(msg);
    }
}
