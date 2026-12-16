package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.dto.VoucherSaveDTO;
import com.yunlin.platform.mapper.VoucherMapper;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.service.VoucherService;
import com.yunlin.platform.vo.VoucherVO;

import java.util.List;

public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {
    @Override
    public List<VoucherVO> listByShop(Long shopId) {
        return List.of();
    }

    @Override
    public VoucherVO detail(Long voucherId) {
        return null;
    }

    @Override
    public Long saveVoucher(VoucherSaveDTO dto) {
        return 0L;
    }
}
