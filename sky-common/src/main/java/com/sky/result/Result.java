package com.sky.result;

import lombok.Data;

import java.io.Serializable;

/**
 * 后端统一返回结果。
 *
 * <p>作用：所有 Controller 统一返回该结构，前端通过 code 判断成功 / 失败：
 * code = 1 成功，code = 0 为业务失败。业务失败时 HTTP 状态码仍是 200，
 * 只有未登录或令牌失效由拦截器返回 HTTP 401。</p>
 *
 * <p>常用工厂方法：
 * <ul>
 *   <li>{@code Result.success()}：操作成功且没有返回数据；</li>
 *   <li>{@code Result.success(data)}：操作成功并携带数据；</li>
 *   <li>{@code Result.error(msg)}：业务失败并返回提示语。</li>
 * </ul>
 * </p>
 *
 * <p>注意：msg 只在失败时使用；成功时保持 null，前端不需要展示。</p>
 */
@Data // Lombok：生成 getter / setter / toString / equals / hashCode
public class Result<T> implements Serializable {

    /** 编码：1 成功，0 及其它数字为失败 */
    private Integer code;

    /** 错误信息 */
    private String msg;

    /** 数据 */
    private T data;

    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.code = 1;
        return result;
    }

    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<>();
        result.data = object;
        result.code = 1;
        return result;
    }

    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.msg = msg;
        result.code = 0;
        return result;
    }
}
