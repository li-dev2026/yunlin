package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.VoucherOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 券订单 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface VoucherOrderMapper extends BaseMapper<VoucherOrder> {
    /**
     * 一人一单的查询侧判断；真正的兜底是 uk_voucher_user 唯一索引
     */
    @Select("SELECT COUNT(*) FROM voucher_order WHERE voucher_id = #{voucherId} AND user_id = #{userId}")
    int countByUserAndVoucher(@Param("voucherId") Long voucherId, @Param("userId") Long userId);

    /**
     * 支付：只允许从待支付推进到已支付，影响行数为 0 说明状态不对
     */
    @Update("UPDATE voucher_order SET status = 2, pay_time = NOW() WHERE id = #{id} AND status = 1")
    int markPaid(@Param("id") Long id);

    /**
     * 核销：只允许从已支付推进到已核销，这一条 SQL 就是防重复核销的核心
     */
    @Update("UPDATE voucher_order SET status = 3, verify_time = NOW() WHERE id = #{id} AND status = 2")
    int markVerified(@Param("id") Long id);

    /**
     * 超时关单：只有待支付能被关闭，已支付的订单不会被误关
     */
    @Update("UPDATE voucher_order SET status = 4 WHERE id = #{id} AND status = 1")
    int closeIfUnpaid(@Param("id") Long id);

    /**
     * 统计某张券的有效销量，用于对账
     */
    @Select("SELECT COUNT(*) FROM voucher_order WHERE voucher_id = #{voucherId} AND status IN (2, 3)")
    int countValidByVoucher(@Param("voucherId") Long voucherId);
}
