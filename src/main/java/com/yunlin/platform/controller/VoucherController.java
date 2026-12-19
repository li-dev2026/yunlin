package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.dto.SeckillDTO;
import com.yunlin.platform.service.SeckillService;
import com.yunlin.platform.service.VoucherService;
import com.yunlin.platform.vo.SeckillVO;
import com.yunlin.platform.vo.VoucherVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 团购券功能
 * 查询公开，抢券需要登录
 */
@Tag(name = "团购券", description = "门店在售团购、团购详情与抢券秒杀")
@RestController
@RequestMapping("/voucher")
@RequiredArgsConstructor
public class VoucherController {

    private final VoucherService voucherService;
    private final SeckillService seckillService;

    // 门店在售团购，只返回上架且未过期的
    @Operation(summary = "门店在售团购列表", description = "只返回上架且未过期的团购券，无需登录")
    @GetMapping("/list/{shopId}")
    public Result<List<VoucherVO>> list(
            @Parameter(description = "门店ID", required = true, example = "1") @PathVariable Long shopId){
        return Result.ok(voucherService.listByShop(shopId));
    }

    // 团购详情：seckillStatus由服务端算好
    @Operation(summary = "团购券详情", description = "返回团购券信息与服务端计算好的秒杀状态，无需登录")
    @GetMapping("/{voucherId}")
    public Result<VoucherVO> detail(
            @Parameter(description = "团购券ID", required = true, example = "1") @PathVariable Long voucherId){
        return Result.ok(voucherService.detail(voucherId));
    }

    // 抢券：最核心的功能
    // 下单返回orderId，前端拿它去支付：返回文案要区分“已抢完”和“每人限领一张”，这两个情况时不同的
    @Operation(summary = "抢券秒杀", description = "限流、Lua 预扣库存、异步落库。state 取值：success 抢券成功、slow 手速太快、off 已下架、not_start 未开始、ended 已结束、sold_out 已抢完、repeat 每人限领一张、failed 落库失败，需要登录")
    @SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
    @PostMapping("/seckill")
    public Result<SeckillVO> seckill(@Valid @RequestBody SeckillDTO dto){
        return Result.ok(seckillService.seckill(dto.getVoucherId()));
    }


}