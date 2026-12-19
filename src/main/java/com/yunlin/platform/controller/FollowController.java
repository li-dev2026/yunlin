package com.yunlin.platform.controller;


import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.service.FollowService;
import com.yunlin.platform.vo.ShopCardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 关注功能
 * 关注用POST、取关用DELETE，语义清楚；重复关注用唯一索引挡住
 */

@Tag(name =  "关注门店", description = "关注、取关、关注状态和共同关注，需要登录")
@SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    // 关注门店
    @Operation(summary = "关注门店", description = "重复关注会被唯一索引挡住，不会产生重复记录")
    @PostMapping("/{shopId}")
    private Result<Void> follow(
            @Parameter(description = "门店ID", required = true, example = "1") @PathVariable Long shopId){
        followService.follow(shopId);
        return Result.ok();
    }


    // 取消关注
    @Operation(summary = "取消关注", description = "删除关注记录并同步移除 Redis Set")
    @DeleteMapping("/{shopId}")
    public Result<Void> unfollow(
            @Parameter(description = "门店ID", required = true, example = "1") @PathVariable Long shopId){
        followService.unfollow(shopId);
        return Result.ok();
    }

    // 是否已关注，只查Redis Set 不查数据库
    @Operation(summary = "是否已关注门店", description = "只查 Redis Set，不查数据库")
    @GetMapping("/check/{shopId}")
    public Result<Boolean> check(
            @Parameter(description = "门店ID", required = true, example = "1") @PathVariable Long shopId){
        return Result.ok(followService.isFollow(shopId));
    }

    // 共同关注：两个 Set 求交集，前端来做“匿名有3家共同收藏”
    @Operation(summary = "共同关注的门店", description = "两个用户关注集合求交集， 返回共同关注门店卡片列表")
    @GetMapping("/common/{userId}")
    public Result<List<ShopCardVO>> common(
            @Parameter(description = "对方用户ID", required = true) @PathVariable Long userId) {
        return Result.ok(followService.common(userId));
    }
}
