package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.mapper.VoucherOrderMapper;
import com.yunlin.platform.pojo.VoucherOrder;
import com.yunlin.platform.service.OrderService;
import com.yunlin.platform.vo.OrderVO;
import com.yunlin.platform.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements OrderService {
    @Override
    public VoucherOrder createOrder(Long voucherId, Long userId) {
        return null;
    }

    @Override
    public void pay(Long orderId) {

    }

    @Override
    public PageVO<OrderVO> pageByUser(Long userId, int page, int pageSize) {
        return null;
    }

    @Override
    public OrderVO detail(Long orderId) {
        return null;
    }

    @Override
    public boolean closeTimeout(Long orderId) {
        return false;
    }

    @Override
    public String issueCode(Long orderId) {
        return "";
    }
}
