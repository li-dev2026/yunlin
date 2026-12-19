package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.dto.VoucherSaveDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.mapper.VoucherMapper;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.service.VoucherService;
import com.yunlin.platform.vo.VoucherVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ShopMapper shopMapper;
    @Override
    public List<VoucherVO> listByShop(Long shopId) {
        return baseMapper.selectOnSaleByShop(shopId).stream().map(this::toVO).toList();
    }

    @Override
    public VoucherVO detail(Long voucherId) {
        Voucher voucher = getById(voucherId);
        if(voucher == null){
            throw new BusinessException("团购不存在");
        }
        return toVO(voucher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveVoucher(VoucherSaveDTO dto) {
        if (dto.getShopId() == null || shopMapper.selectById(dto.getShopId()) == null) {
            throw new BusinessException("门店不存在");
        }
        Voucher voucher = new Voucher();
        voucher.setShopId(dto.getShopId());
        voucher.setTitle(dto.getTitle());
        voucher.setSubTitle(dto.getSubTitle());
        voucher.setOriginPrice(dto.getOriginPrice());
        voucher.setPrice(dto.getPrice());
        voucher.setStock(dto.getStock());
        voucher.setSold(0);
        voucher.setBeginTime(dto.getBeginTime());
        voucher.setEndTime(dto.getEndTime());
        voucher.setStatus(1);
        voucher.setCreateTime(LocalDateTime.now());
        voucher.setUpdateTime(LocalDateTime.now());
        save(voucher);

        // 秒杀库存必须在 Redis 里面有一份，Lua 脚本只认这个键；
        // 这一步抛异常会让数据库插入一起回滚，避免出现“库里有券、Redis 没库存”的半成品
        long ttlSeconds = Duration.between(LocalDateTime.now(), dto.getEndTime()).toSeconds() + 86_400;
        stringRedisTemplate.opsForValue().set(
                RedisConstants.STOCK_VOUCHER_KEY + voucher.getId(),
                String.valueOf(dto.getStock()),
                Duration.ofSeconds(Math.max(ttlSeconds, 60)));
        return voucher.getId();
    }

    // 实体转VO：算展示态，把id转成字符串，前端不需要知道数据库里面的Long
    private VoucherVO toVO(Voucher voucher) {
        VoucherVO vo = new VoucherVO();
        vo.setId(String.valueOf(voucher.getId()));
        vo.setShopId(String.valueOf(voucher.getShopId()));
        vo.setTitle(voucher.getTitle());
        vo.setSubTitle(voucher.getSubTitle());
        vo.setOriginPrice(voucher.getOriginPrice());
        vo.setPrice(voucher.getPrice());
        vo.setStock(voucher.getStock());
        vo.setSold(voucher.getSold());
        vo.setBeginTime(voucher.getBeginTime());
        vo.setEndTime(voucher.getEndTime());
        vo.setStatus(voucher.getStatus());
        vo.setSeckillState(seckillState(voucher));
        return vo;
    }


    // 抢购按钮的状态由服务算，不依靠前端判断
    private String seckillState(Voucher voucher) {
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getStatus() == null || voucher.getStatus() != 1) {
            return "已下架";
        }
        if (now.isBefore(voucher.getBeginTime())) {
            return "未开始";
        }
        if (now.isAfter(voucher.getEndTime())) {
            return "已结束";
        }
        if (voucher.getStock() == null || voucher.getStock() <= 0) {
            return "已抢完";
        }
        return "进行中";
    }
}
