package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.ShopQueryDTO;
import com.yunlin.platform.service.ShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 门店浏览部分
 * 全部公开不用登录也可以看到，登录之后可以额外返回followed这类个性化状态
 */
@Tag(name = "门店浏览", description = "门店分页、附近门店、详情与热门榜，均无需登录")
@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    // 门店分页部分：支持关键字、状态筛选，参数检验交给ShopQueryDTO
    @Operation(summary = "门店分页详情", description = "支持关键字、状态筛选，按照近30天的销量进行排列")
    @GetMapping("/page")
    public Result page(@Valid ShopQueryDTO query){
        return Result.ok(shopService.pageQuery(query));
    }
    // 附近门店：lng 与 lat必须成对传，只传一个会退化成普通分页
    @Operation(summary = "附近门店", description = "按照距离升序返回；lng 与 lat 必须成对传，直传一个会退还成普通分页")
    @GetMapping("/nearby")
    public Result nearby(@Valid ShopQueryDTO query){
        return Result.ok(shopService.nearby(query));
    }
    // 门店详情：异常分会团购、评价、访问量与AI摘要。
    @Operation(summary = "门店详情", description = "返回门店的基本信息、是否已关注、在售团购与最新的三条评价")
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id){
        return Result.ok(shopService.detail(id));
    }

    // 热门表：榜单为空 Service 应该降级评分查库，不应该返回空页面
    @Operation(summary = "门店热门榜", description = "榜单为空的时候按照评分查库兜底，不会返回空列表")
    @GetMapping("/hot")
    public Result hot(@RequestParam(defaultValue = "10" ) int limit){
        return Result.ok(shopService.hot(limit));
    }
}
