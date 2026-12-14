package com.yunlin.platform.common;

import lombok.Data;

/**
 * 统一返回
 * 给前端的：code返回错误码，msg提示信息，data里面是业务数据
 * 规定：200 成功，400 业务失败，401 未登录，404 不存在，500 服务端错误，501 功能未实现
 */
@Data
public class Result {

    private int code;
    private String msg;
    private Object data;

    private Result(int code, String msg, Object data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static Result ok(){
        return new Result(200, "ok", null);
    }

    public static Result ok(Object data){
        return new Result(200, "ok", data);
    }

    public static Result error(int code, String msg){
        return new Result(code, msg, null);
    }
}
