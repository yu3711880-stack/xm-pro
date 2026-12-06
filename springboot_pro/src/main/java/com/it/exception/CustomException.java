package com.it.exception;

import lombok.Data;

@Data
public class CustomException extends RuntimeException{
    private String code;
    private String msg;
    // 注意参数顺序：先状态码，后提示信息，和 Result.error(code, msg) 保持一致
    public CustomException(String code, String msg){
        super(msg);
        this.code=code;
        this.msg=msg;
    }
}
