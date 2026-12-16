package com.yunlin.platform.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yunlin.platform.dto.VoucherSaveDTO;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.vo.VoucherVO;
import java.util.List;

/**
 * 团购券服务
 * <p>只定义能力，不写实现细节；返回 VO，不向调用方暴露实体以外的东西。</p>
 */
public interface VoucherService extends IService<Voucher> {

    /** 门店在售团购 */
    List<VoucherVO> listByShop(Long shopId);

    /** 团购详情 */
    VoucherVO detail(Long voucherId);

    /** 创建团购并同步 Redis 秒杀库存 */
    Long saveVoucher(VoucherSaveDTO dto);
}
