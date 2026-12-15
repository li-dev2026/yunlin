package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.ShopQueryDTO;
import com.yunlin.platform.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 门店浏览部分
 * 全部公开不用登录也可以看到，登录之后可以额外返回followed这类个性化状态
 */
@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    // 门店分页部分：支持关键字、状态筛选，参数检验交给ShopQueryDTO
    @GetMapping("/page")
    public Result page(@Valid ShopQueryDTO query){
        return Result.ok(shopService.pageQuery(query));
    }
    // 附近门店：lng 与 lat必须成对传，只传一个会退化成普通分页
    @GetMapping("/nearby")
    public Result nearby(@Valid ShopQueryDTO query){
        return Result.ok(shopService.nearby(query));
    }
    // 门店详情：异常分会团购、评价、访问量与AI摘要。
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id){
        return Result.ok(shopService.detail(id));
    }

    // 热门表：榜单为空 Service 应该降级评分查库，不应该返回空页面
    @GetMapping("/hot")
    public Result hot(@RequestParam(defaultValue = "10" ) int limit){
        return Result.ok(shopService.hot(limit));
    }
}
