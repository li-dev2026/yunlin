package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.Voucher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 团购券 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface VoucherMapper extends BaseMapper<Voucher> {
    /**
     * 扣库存：判断与修改放在一条 SQL 里，用影响行数判断是否成功，避免先查后改导致超卖
     */
    @Update("UPDATE voucher SET stock = stock - 1, sold = sold + 1 WHERE id = #{id} AND stock > 0")
    int decreaseStock(@Param("id") Long id);

    /**
     * 回补库存：订单超时关闭时调用，sold > 0 兜底防止回补成负数
     */
    @Update("UPDATE voucher SET stock = stock + 1, sold = sold - 1 WHERE id = #{id} AND sold > 0")
    int increaseStock(@Param("id") Long id);

    /**
     * 查询门店在售团购，按价格升序
     */
    @Select("SELECT * FROM voucher WHERE shop_id = #{shopId} AND status = 1 " +
            "AND begin_time <= NOW() AND end_time >= NOW() ORDER BY price")
    List<Voucher> selectOnSaleByShop(@Param("shopId") Long shopId);
}
