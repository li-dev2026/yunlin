package com.yunlin.platform.handler;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.exception.UnauthorizedException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

/** 编写全局异常处理器
 * 主要分成4类：可预测的业务失败，参数校验失败，功能未实现，兜底处理
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 1.业务失败：例如验证码错误，库存不足等。
    // 使用 warn 不用 error：不是真正的业务报错，不会导致程序出问题
    @ExceptionHandler(BusinessException.class)
    public Result handleBusiness(BusinessException e){
        log.warn("业务异常 code={} msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // 未登录：返回 HTTP 401，和拦截器保持同一种响应语义
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleUnauthorized(UnauthorizedException e) {
        return Result.error(401, e.getMessage());
    }

    // 数据校验失败

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleInvalidBody(MethodArgumentNotValidException e) {
        return Result.error(400, collectFieldErrors(e.getBindingResult().getFieldErrors()));
    }

    // 表单或查询参数绑定失败，例如 ShopQueryDTO 上的 @Min 不满足
    @ExceptionHandler(BindException.class)
    public Result handleBind(BindException e) {
        return Result.error(400, collectFieldErrors(e.getBindingResult().getFieldErrors()));
    }

    // 方法参数上的 @Validated 校验失败
    @ExceptionHandler(ConstraintViolationException.class)
    public Result handleConstraint(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .collect(Collectors.joining("；"));
        return Result.error(400, msg);
    }

    // 功能还没实现：明确告诉前端是“没做”，不要伪装成 500
    @ExceptionHandler(UnsupportedOperationException.class)
    public Result handleTodo(UnsupportedOperationException e) {
        log.warn("方法尚未实现：{}", e.getMessage());
        return Result.error(501, "功能尚未实现：" + e.getMessage());
    }

    //兜底：日志里留完整的异常堆栈信息，返回给前端的只有一句人话
    @ExceptionHandler(Exception.class)
    public Result handleOther(Exception e) {
        log.error("未预期异常", e);
        return Result.error(500, "服务器忙，请稍后再试");
    }

    private String collectFieldErrors( List<FieldError> errors) {
        if(errors.isEmpty()){
            return  "参数不合法";
        }
        return errors.stream()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .collect(Collectors.joining("；"));
    }
}
