package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.dto.ShopQueryDTO;
import com.yunlin.platform.dto.ShopSaveDTO;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.vo.HotShopVO;
import com.yunlin.platform.vo.PageVO;
import com.yunlin.platform.vo.ShopCardVO;
import com.yunlin.platform.vo.ShopDetailVO;

import java.util.List;

/**
 * 门店服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface ShopService extends IService<Shop> {

    /** 门店分页列表，支持关键字与状态筛选 */
    PageVO<ShopCardVO> pageQuery(ShopQueryDTO query);

    /** 附近门店，按距离升序 */
    List<ShopCardVO> nearby(ShopQueryDTO query);

    /** 门店详情，聚合团购、评价、访问量与 AI 摘要 */
    ShopDetailVO detail(Long shopId);

    /** 热门门店榜 */
    List<HotShopVO> hot(int limit);

    /** 新增门店，返回门店 id */
    Long saveShop(ShopSaveDTO dto);
}
