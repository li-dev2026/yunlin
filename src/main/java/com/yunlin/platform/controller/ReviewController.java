package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.dto.ReviewCreateDTO;
import com.yunlin.platform.service.ReviewService;
import com.yunlin.platform.vo.PageVO;
import com.yunlin.platform.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价接口
 * 列表公开，发表评论必须是本人已经核销的订单
 */
@Tag(name = "门店评价", description = "发布评价与门店评价查询")
@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // 发布评价：订单归属状态校验在Service，Controller只负责接收参数
    @Operation(summary = "发布评价", description = "只有本人已核销的订单可以评价，需要登录")
    @SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ReviewCreateDTO dto){
        reviewService.create(dto);
        return Result.ok();
    }

    //门店评价分页
    @Operation(summary = "门店评价分页", description = "按门店分页查询评价列表，无需登录")
    @GetMapping("/page")
    public Result<PageVO<ReviewVO>> page(
            @Parameter(description = "门店ID", required = true, example = "1") @RequestParam Long shopId,
            @Parameter(description = "页码，从 1 开始", example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数", example = "10") @RequestParam(defaultValue = "10") int pageSize){
        return Result.ok(reviewService.pageByShop(shopId, page, pageSize));
    }

    // 最新几条门店详情页用
    @Operation(summary = "最新评价", description = "返回门店最新几条评价，供门店详情页使用，无需登录")
    @GetMapping("/latast")
    public Result<List<ReviewVO>> latest(
            @Parameter(description = "门店ID", required = true, example = "1") @RequestParam Long shopId,
            @Parameter(description = "返回条数，默认 3，最大 20（超出按 20 处理）", example = "3") @RequestParam(defaultValue = "3") int limit){
        return Result.ok(reviewService.latest(shopId, limit));
    }
}