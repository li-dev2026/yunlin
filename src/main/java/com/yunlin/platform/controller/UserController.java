package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.LoginFormDTO;
import com.yunlin.platform.dto.SendCodeDTO;
import com.yunlin.platform.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户与登录接口
 * <p>这四个接口是唯一不需要登录就能访问的写接口，其余接口全靠拦截器兜住。</p>
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 发送验证码：同一手机号 60 秒一次，限流在 Service 里用 SETNX 做
     */
    @PostMapping("/code")
    public Result sendCode(@Valid @RequestBody SendCodeDTO dto) {
        userService.sendCode(dto.getPhone());
        return Result.ok();
    }

    /**
     * 验证码登录：返回 token，前端存 localStorage，后续请求放 authorization 头
     */
    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginFormDTO form) {
        return Result.ok(userService.login(form));
    }

    /**
     * 退出登录：删 Redis 里的登录态，前端同时清 localStorage
     */
    @PostMapping("/logout")
    public Result logout() {
        userService.logout();
        return Result.ok();
    }

    /**
     * 当前登录用户，前端刷新页面时用它恢复登录态
     */
    @GetMapping("/me")
    public Result me() {
        System.out.println(CurrentHolder.getUserId());
        return Result.ok(userService.me());
    }
}