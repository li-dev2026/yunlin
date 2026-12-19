package com.yunlin.platform.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一返回
 * 给前端的：code返回错误码，msg提示信息，data里面是业务数据
 * 规定：200 成功，400 业务失败，401 未登录，404 不存在，500 服务端错误，501 功能未实现
 */
@Schema(description = "统一返回结果")
@Data
public class Result<T> {

    /** 业务状态码：200成功，400业务失败，401未登录，404不存在，500服务端错误，501功能未实现 */
    @Schema(description = "业务状态码：200成功，400业务失败，401未登录，404不存在，500服务端错误，501功能未实现", example = "200")
    private int code;

    /** 提示信息 */
    @Schema(description = "提示信息", example = "ok")
    private String msg;

    /** 业务数据 */
    @Schema(description = "业务数据")
    private T data;

    private Result(int code, String msg, T data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static Result<Void> ok(){
        return new Result<>(200, "ok", null);
    }

    public static <T> Result<T> ok(T data){
        return new Result<>(200, "ok", data);
    }

    public static <T> Result<T> error(int code, String msg){
        return new Result<>(code, msg, null);
    }
}