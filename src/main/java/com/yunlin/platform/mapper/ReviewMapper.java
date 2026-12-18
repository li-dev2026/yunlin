package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评价 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    /**
     * 门店平均分，用于详情页与后台看板
     */
    @Select("SELECT ROUND(AVG(score), 1) FROM review WHERE shop_id = #{shopId} AND status = 1")
    BigDecimal avgScore(@Param("shopId") Long shopId);

    /**
     * 最新几条评价：详情页只展示三条，不必走分页
     */
    @Select("SELECT * FROM review WHERE shop_id = #{shopId} AND status = 1 ORDER BY create_time DESC LIMIT #{limit}")
    List<Review> selectLatest(@Param("shopId") Long shopId, @Param("limit") int limit);
}
