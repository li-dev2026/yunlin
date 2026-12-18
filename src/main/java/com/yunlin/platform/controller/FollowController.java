package com.yunlin.platform.controller;


import com.yunlin.platform.common.Result;
import com.yunlin.platform.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 关注功能
 * 关注用POST、取关用DELETE，语义清楚；重复关注用唯一索引挡住
 */

@RestController
@RequestMapping("/follow")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    // 关注门店
    @PostMapping("/{shopId}")
    private Result follow(@PathVariable Long shopId){
        followService.follow(shopId);
        return Result.ok();
    }

    // 取消关注
    @DeleteMapping("/{shopId}")
    public Result unfollow(@PathVariable Long shopId){
        followService.unfollow(shopId);
        return Result.ok();
    }

    // 是否已关注，只查Redis Set 不查数据库
    @GetMapping("/check/{shopId}")
    public Result check(@PathVariable Long shopId){
        return Result.ok(followService.isFollow(shopId));
    }

    // 共同关注：两个 Set 求交集，前端来做“匿名有3家共同收藏”
    @GetMapping("/common/{userId}")
    public Result common(@PathVariable Long userId) {
        return Result.ok(followService.common(userId));
    }
}
