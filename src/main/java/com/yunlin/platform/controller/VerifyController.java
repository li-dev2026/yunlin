package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.dto.VerifyDTO;
import com.yunlin.platform.service.VerifyService;
import com.yunlin.platform.vo.VerifyVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 商家核销功能
 * 用POST而不是GET：核销主要是写操作，GET会被浏览器读取，容易造成“还没点就直接核销了”
 */
@Tag(name = "到店核销", description = "商家核销券码，需要登录")
@SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
@RestController
@RequestMapping("/verify")
@RequiredArgsConstructor
public class VerifyController {

    private final VerifyService verifyService;

    // 核销券码：operatorId取当前登录商家

    @Operation(summary = "核销券码", description = "商家提交用户的券码完成核销，操作人取当前登录用户")
    @PostMapping
    public Result<VerifyVO> verify(@Valid @RequestBody VerifyDTO dto) {
        Long operatorId = CurrentHolder.requireUserId();
        return Result.ok(verifyService.verify(dto.getCode(), operatorId));
    }
}
