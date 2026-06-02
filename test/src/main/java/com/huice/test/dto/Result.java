package com.huice.test.dto;


import lombok.Data;

//同意返回结果

@Data
public class Result<T> {
    //状态码
    private int code;
    //响应消息
    private String msg;
    //响应数据
    private T data;

    //正确返回

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;

    }

    //错误返回
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<T>();
        result.setCode(500);
        result.setMsg(message);
        result.setData(null);
        return result;

    }

}
