package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.dto.ReviewCreateDTO;
import com.yunlin.platform.pojo.Review;
import com.yunlin.platform.vo.PageVO;
import com.yunlin.platform.vo.ReviewVO;
import java.util.List;

/**
 * 评价服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface ReviewService extends IService<Review> {

    /** 发布评价，只有已核销订单可以评价 */
    void create(ReviewCreateDTO dto);

    /** 门店评价分页 */
    PageVO<ReviewVO> pageByShop(Long shopId, int page, int pageSize);

    /** 最新几条评价，详情页用 */
    List<ReviewVO> latest(Long shopId, int limit);
}
