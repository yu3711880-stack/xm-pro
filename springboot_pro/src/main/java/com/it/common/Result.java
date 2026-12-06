package com.it.common;

import lombok.Data;

@Data
/**
 * 统一返回包装类
 */
public class Result {
    private String code;  //状态码：200成功，500系统异常，400参数错误等
    private String msg;   //提示信息，给前端看的文字
    private Object data;  //返回的数据对象

    //静态方法，响应成功，不带返回数据
    public static Result success(){
      Result result = new Result();
      result.setCode("200");
      result.setMsg("操作成功");
      return result;
    }

    //静态方法，默认失败，返回系统错误的数据
    public static Result error(){
        Result result = new Result();
        result.setCode("500");
        result.setMsg("系统错误");
        return result;
    }

    //静态方法，失败，返回自定义的错误码和自定义的错误提示
    public static Result error(String code,String msg){
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    //静态方法:成功，并且携带返回数据data
    public static Result success(Object data){
        Result result = success();
        result.setData(data);
        return result;
    }
}
