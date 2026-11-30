package com.sky.exception;

/**
 * 业务异常基类。
 *
 * <p>作用：Service 层发现业务规则不满足时直接抛出，由 GlobalExceptionHandler 捕获，
 * 统一转换成 {@code Result.error(msg)} 返回前端，不需要每个 Controller 写 try-catch。</p>
 *
 * <p>特点：继承 RuntimeException（非受检异常），不会强制调用方捕获；
 * msg 会原样返回给前端，因此应写用户能看懂的中文提示。</p>
 *
 * <p>子类：AccountNotFoundException、PasswordErrorException、AccountLockedException
 * 用于区分登录失败的具体原因，处理方法仍然是基类这一套。</p>
 */
public class BaseException extends RuntimeException {

    public BaseException() {
    }

    public BaseException(String msg) {
        super(msg);
    }
}
