package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.SeckillDTO;
import com.yunlin.platform.service.SeckillService;
import com.yunlin.platform.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 团购券功能
 * 查询公开，抢券需要登录
 */
@RestController
@RequestMapping("/voucher")
@RequiredArgsConstructor
public class VoucherController {

    private final VoucherService voucherService;
    private final SeckillService seckillService;

    // 门店在售团购，只返回上架且未过期的
    @GetMapping("/list/{shopId}")
    public Result list(@PathVariable Long shopId){
        return Result.ok(voucherService.listByShop(shopId));
    }

    // 团购详情：seckillStatus由服务端算好
    @GetMapping("/{voucherId}")
    public Result detail(@PathVariable Long voucherId){
        return Result.ok(voucherService.detail(voucherId));
    }

    // 抢券：最核心的功能
    // 下单返回orderId，前端拿它去支付：返回文案要区分“已抢完”和“每人限领一张”，这两个情况时不同的
    @PostMapping("/seckill")
    public Result seckill(@Valid @RequestBody SeckillDTO dto){
        return Result.ok(seckillService.seckill(dto.getVoucherId()));
    }


}
