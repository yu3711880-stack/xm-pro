package com.it.exception;

import com.it.common.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice("com.it.controller")

public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)

    @ResponseBody //返回json数据
    public Result error(Exception e){
        e.printStackTrace();
        return Result.error();
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseBody //上传超过 spring.servlet.multipart 的配置时，给个能看懂的提示
    public Result uploadTooLarge(MaxUploadSizeExceededException e){
        return Result.error("500","文件过大，单个文件不能超过 5MB");
    }

    @ExceptionHandler(CustomException.class)
    @ResponseBody //返回json数据
    public Result error(CustomException e){
        return Result.error(e.getCode(),e.getMsg());
    }

}
