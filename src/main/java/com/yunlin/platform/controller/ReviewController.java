package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.ReviewCreateDTO;
import com.yunlin.platform.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 评价接口
 * 列表公开，发表评论必须是本人已经核销的订单
 */
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // 发布评价：订单归属状态校验在Service，Controller只负责接收参数
    @PostMapping
    public Result create(@Valid @RequestBody ReviewCreateDTO dto){
        reviewService.create(dto);
        return Result.ok();
    }

    //门店评价分页
    @GetMapping("/page")
    public Result page(@RequestParam Long shopId,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int pageSize){
        return Result.ok(reviewService.pageByShop(shopId, page, pageSize));
    }

    // 最新几条门店详情页用
    @GetMapping("/latast")
    public Result latest(@RequestParam Long shopId,
                         @RequestParam(defaultValue = "3") int limit){
        return Result.ok(reviewService.latest(shopId, limit));
    }
}
