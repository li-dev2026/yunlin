package com.yunlin.platform.controller;


import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.service.SignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 签到功能
 * 签到用位图，一个用户一个月只占4个字节，连续天数从今天往回数位
 */
@Tag(name = "签到", description = "每日签到与当月签到日历，需要登录")
@SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
@RestController
@RequestMapping("/sign")
@RequiredArgsConstructor
public class SignController {

    private final SignService signService;

    // 今日签到，重复签到不应该报错，返回已签到状态即可
    @Operation(summary = "今日签到", description = "写签到位图并发放积分；重复签到不报错，返回最新的签到状态")
    @PostMapping
    public Result sign(){
        return Result.ok(signService.sign());
    }

    // 签到状态：今日是否已签、连续签到天数，当月日历
    @Operation(summary = "签到状态", description = "返回今日是否已签、连续签到天数、累计积分与当月签到日历")
    @GetMapping("/status")
    public Result status(){
        return Result.ok(signService.status());
    }
}
