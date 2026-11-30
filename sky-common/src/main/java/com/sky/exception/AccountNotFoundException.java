package com.sky.exception;

/**
 * 账号不存在异常。
 *
 * <p>作用：登录时按用户名查不到员工，或用户名为空时抛出，
 * 由 GlobalExceptionHandler 统一处理并提示“账号不存在”。</p>
 *
 * <p>注意：提示语刻意不区分“用户名不存在”和“密码错误”之外的细节，
 * 避免向前端泄露账号是否存在；当前课程实现仍分别提示，可按安全要求调整。</p>
 */
public class AccountNotFoundException extends BaseException {

    public AccountNotFoundException() {
    }

    public AccountNotFoundException(String msg) {
        super(msg);
    }
}
