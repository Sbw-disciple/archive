package com.brand.entity;

import java.io.Serializable;

/**
 * 统一返回结果
 * flag 成功标志、code 状态码、message 提示、data 数据
 */
public class Result<T> implements Serializable {

    /** 成功 */
    public static final int OK = 20000;
    /** 失败 */
    public static final int ERROR = 20001;

    private boolean flag;
    private Integer code;
    private String message;
    private T data;

    public Result() {
    }

    public Result(boolean flag, Integer code, String message) {
        this.flag = flag;
        this.code = code;
        this.message = message;
    }

    public Result(boolean flag, Integer code, String message, T data) {
        this.flag = flag;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
