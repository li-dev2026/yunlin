package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.service.OrderService;
import com.yunlin.platform.vo.OrderVO;
import com.yunlin.platform.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 订单接口
 * 全部需要登录，UserId从CurrentHolder拿，不传前端，保证数据安全
 */

@Tag(name = "订单", description = "我的订单、订单详情、模拟支付与出券码，全部需要登录")
@SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {


    private final OrderService orderService;


    // 我的订单分页
    @Operation(summary = "我的订单分页", description = "按照当前登陆用户查询订单")
    @GetMapping("/page")
    public Result<PageVO<OrderVO>> page(
            @Parameter(description = "页码，从 1 开始",example = "1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数", example = "10") @RequestParam(defaultValue = "10") int pageSize){
        Long userId = CurrentHolder.requireUserId();
        return Result.ok(orderService.pageByUser(userId, page, pageSize));
    }

    /** 订单详情 */
    @Operation(summary = "订单详情", description = "只能查看自己的订单")
    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(
            @Parameter(description = "订单号", required = true) @PathVariable Long orderId) {
        return Result.ok(orderService.detail(orderId));
    }

    /** 模拟支付回调：真实环境由支付平台异步通知，这里用接口代替，方便演示状态流转 */
    @Operation(summary = "模拟支付", description = "模拟支付平台回调，将订单推进成已支付并发放积分，仅本人订单可操作")
    @PostMapping("/{orderId}/pay")
    public Result<Void> pay(
            @Parameter(description = "订单号", required = true) @PathVariable Long orderId) {
        orderService.pay(orderId);
        return Result.ok();
    }

    /** 出券码：支付成功后才允许，返回的码拿去给商家扫 */
    @Operation(summary = "生成券码", description = "支付成功后允许，返回给商家核销的券码")
    @PostMapping("/{orderId}/code")
    public Result<String> code(
            @Parameter(description = "订单号", required = true) @PathVariable Long orderId) {
        return Result.ok(orderService.issueCode(orderId));
    }
}
