package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.dto.LoginFormDTO;
import com.yunlin.platform.dto.SendCodeDTO;
import com.yunlin.platform.service.UserService;
import com.yunlin.platform.vo.LoginVO;
import com.yunlin.platform.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户与登录接口
 * <p>这四个接口是唯一不需要登录就能访问的写接口，其余接口全靠拦截器兜住。</p>
 */
@Tag(name = "用户", description = "验证码、登录、退出与当前用户信息")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 发送验证码：同一手机号 60 秒一次，限流在 Service 里用 SETNX 做
     */
    @Operation(summary = "发送登录验证码", description = "同一手机号 60 秒内只能发送一次")
    @PostMapping("/code")
    public Result<Void> sendCode(@Valid @RequestBody SendCodeDTO dto) {
        userService.sendCode(dto.getPhone());
        return Result.ok();
    }

    /**
     * 验证码登录：返回 token，前端存 localStorage，后续请求放 authorization 头
     */
    @Operation(summary = "验证码登录", description = "返回 token 与用户信息，后续请求在 authorization 请求头携带 token")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginFormDTO form) {
        return Result.ok(userService.login(form));
    }

    /**
     * 退出登录：删 Redis 里的登录态，前端同时清 localStorage
     */
    @Operation(summary = "退出登录", description = "删除 Redis 中的登录态，需要登录")
    @SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        return Result.ok();
    }

    /**
     * 当前登录用户，前端刷新页面时用它恢复登录态
     */
    @Operation(summary = "获取当前登录用户", description = "前端刷新页面时用它恢复登录态，需要登录")
    @SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
    @GetMapping("/me")
    public Result<UserVO> me() {
        System.out.println(CurrentHolder.getUserId());
        return Result.ok(userService.me());
    }
}