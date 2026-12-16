package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 订单接口
 * 全部需要登录，UserId从CurrentHolder拿，不传前端，保证数据安全
 */

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {


    private final OrderService orderService;


    // 我的订单分页
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int pageSize){
        Long userId = CurrentHolder.requireUserId();
        return Result.ok(orderService.pageByUser(userId, page, pageSize));
    }

    /** 订单详情 */
    @GetMapping("/{orderId}")
    public Result detail(@PathVariable Long orderId) {
        return Result.ok(orderService.detail(orderId));
    }

    /** 模拟支付回调：真实环境由支付平台异步通知，这里用接口代替，方便演示状态流转 */
    @PostMapping("/{orderId}/pay")
    public Result pay(@PathVariable Long orderId) {
        orderService.pay(orderId);
        return Result.ok();
    }

    /** 出券码：支付成功后才允许，返回的码拿去给商家扫 */
    @PostMapping("/{orderId}/code")
    public Result code(@PathVariable Long orderId) {
        return Result.ok(orderService.issueCode(orderId));
    }
}
