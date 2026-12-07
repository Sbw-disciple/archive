package com.sias.brand.common;

import java.io.Serializable;
import lombok.Data;

/**
 * 统一响应结果。
 * 三个服务（提供者、消费者、降级逻辑）返回同一种结构，前端和 PostMan 测试时格式一致。
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 200 成功，500 失败，503 服务降级 */
    private Integer code;

    private String msg;

    private T data;

    public static <T> Result<T> ok(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> fail(String msg) {
        return fail(500, msg);
    }

    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}
