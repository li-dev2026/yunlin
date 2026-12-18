package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.pojo.Follow;
import com.yunlin.platform.vo.ShopCardVO;
import java.util.List;

/**
 * 关注门店服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface FollowService extends IService<Follow> {

    /** 关注，先落库再写 Set */
    void follow(Long shopId);

    /** 取关，先删库再删 Set */
    void unfollow(Long shopId);

    /** 是否已关注，只查 Set 不查库 */
    boolean isFollow(Long shopId);

    /** 共同关注的门店，两个 Set 求交集 */
    List<ShopCardVO> common(Long otherUserId);
}
