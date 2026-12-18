package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.ShopSaveDTO;
import com.yunlin.platform.dto.VoucherSaveDTO;
import com.yunlin.platform.service.ShopService;
import com.yunlin.platform.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ShopService shopService;
    private final VoucherService voucherService;

    //新增门店：创建后缓存为空，第一次访问走库，属于正常的冷启动

    @PostMapping("/shop")
    public Result saveShop(@Valid @RequestBody ShopSaveDTO dto){
        // TODO 角色校验：CurrentHolder 取到用户后判断 role，运营和商家才允许
        return Result.ok(shopService.saveShop(dto));
    }

    // 新建团购：必须同时把库存写进Redis，否则秒杀读到空库存就会把所有人判为已抢完
    @PostMapping("/voucher")
    public Result saveVoucher(@Valid @RequestBody VoucherSaveDTO dto){
        return Result.ok(voucherService.saveVoucher(dto));
    }
}
