package com.yunlin.platform.controller;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.common.Result;
import com.yunlin.platform.config.OpenApiConfig;
import com.yunlin.platform.dto.ShopSaveDTO;
import com.yunlin.platform.dto.VoucherSaveDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.UserMapper;
import com.yunlin.platform.pojo.User;
import com.yunlin.platform.service.ShopService;
import com.yunlin.platform.service.VoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "运营管理", description = "新增门店与新建团购，仅运营角色（role=3）可访问")
@SecurityRequirement(name = OpenApiConfig.AUTH_SCHEME)
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ShopService shopService;
    private final VoucherService voucherService;
    private final UserMapper userMapper;

    // 新增门店：创建后缓存为空，第一次访问走库，属于正常的冷启动

    @Operation(summary = "新增门店", description = "仅运营角色可调用；新店初始为待审核状态，同时把坐标写入 Redis GEO；返回门店ID")
    @PostMapping("/shop")
    public Result<Long> saveShop(@Valid @RequestBody ShopSaveDTO dto){
        requireAdminRole();
        return Result.ok(shopService.saveShop(dto));
    }

    // 新建团购：必须同时把库存写进Redis，否则秒杀读到空库存就会把所有人判为已抢完
    @Operation(summary = "新建团购", description = "仅运营角色可调用；创建团购券并同步把库存写入 Redis，保证秒杀可读到库存；返回团购券ID")
    @PostMapping("/voucher")
    public Result<Long> saveVoucher(@Valid @RequestBody VoucherSaveDTO dto){
        requireAdminRole();
        return Result.ok(voucherService.saveVoucher(dto));
    }

    /**
     * 管理端接口只允许运营角色（role=3）调用，普通用户与商家调用返回 403 业务码
     */
    private void requireAdminRole() {
        Long userId = CurrentHolder.requireUserId();
        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() == null || user.getRole() != 3) {
            throw new BusinessException(403, "无权限执行运营操作");
        }
    }
}