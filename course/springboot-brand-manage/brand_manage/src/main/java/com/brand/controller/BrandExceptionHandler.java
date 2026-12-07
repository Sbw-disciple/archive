package com.brand.controller;

import com.brand.entity.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 统一异常处理
 * <p>
 * 控制层抛出的异常统一包装成 Result 返回，避免把 500 堆栈直接暴露给前端
 */
@ControllerAdvice
public class BrandExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public Result error(Exception e) {
        e.printStackTrace();
        return new Result(false, Result.ERROR, e.getMessage());
    }
}
