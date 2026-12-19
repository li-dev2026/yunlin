package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.mapper.VoucherMapper;
import com.yunlin.platform.mapper.VoucherOrderMapper;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.pojo.VoucherOrder;
import com.yunlin.platform.service.OrderService;
import com.yunlin.platform.service.PointService;
import com.yunlin.platform.service.ShopCacheService;
import com.yunlin.platform.utils.RedisIdWorker;
import com.yunlin.platform.vo.OrderVO;
import com.yunlin.platform.vo.PageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements OrderService {

    /** 券码去掉容易看错的 0/O/1/I，收银员口头报码时不会听错 */
    private static final char[] CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_LENGTH = 8;
    private static final Duration CODE_TTL = Duration.ofDays(30);

    /** 超时关单后回补 Redis 库存，库存键不存在时返回 0 */
    private static final DefaultRedisScript<Long> RESTORE_STOCK_SCRIPT = new DefaultRedisScript<>();

    /** 一单一码：已存在券码直接返回，不存在才创建 */
    private static final DefaultRedisScript<String> ISSUE_CODE_SCRIPT = new DefaultRedisScript<>();

    static {
        RESTORE_STOCK_SCRIPT.setLocation(new ClassPathResource("lua/restore_stock.lua"));
        RESTORE_STOCK_SCRIPT.setResultType(Long.class);
        ISSUE_CODE_SCRIPT.setLocation(new ClassPathResource("lua/issue_code.lua"));
        ISSUE_CODE_SCRIPT.setResultType(String.class);
    }

    /** 支付超时时间（分钟），与 SeckillServiceImpl 返回的 payDeadline、延迟消息保持一致 */
    @Value("${yunlin.order.pay-timeout-minutes:30}")
    private int payTimeoutMinutes;

    private final StringRedisTemplate stringRedisTemplate;
    private final VoucherMapper voucherMapper;
    private final ShopMapper shopMapper;
    private final RedisIdWorker redisIdWorker;
    private final VoucherOrderMapper orderMapper;
    private final PointService pointService;
    private final ShopCacheService shopCacheService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VoucherOrder createOrder(Long voucherId, Long userId) {
        // 1. 查询侧判重，挡住绝大多数重复请求
        if (orderMapper.countByUserAndVoucher(voucherId, userId) > 0) {
            throw new BusinessException("每人限领一张");
        }
        // 2. 条件扣减，影响行数为 0 说明库存已空
        if (voucherMapper.decreaseStock(voucherId) == 0) {
            throw new BusinessException("已抢完");
        }
        Voucher voucher = voucherMapper.selectById(voucherId);
        if (voucher == null) {
            // 抛异常让事务把上面的库存扣减一起回滚
            throw new BusinessException("团购不存在");
        }
        VoucherOrder order = new VoucherOrder();
        order.setId(redisIdWorker.nextId("order"));
        order.setVoucherId(voucherId);
        order.setUserId(userId);
        order.setAmount(voucher.getPrice());
        order.setStatus(1);
        order.setCreateTime(LocalDateTime.now());
        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            // 3. 唯一索引 uk_voucher_user 兜底：并发下重复插入走这里，事务回滚，库存不会被扣掉
            throw new BusinessException("每人限领一张");
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void pay(Long orderId) {
        VoucherOrder order = getById(orderId);
        if(order == null){
            throw new BusinessException("订单不存在");
        }
        if(!order.getUserId().equals(CurrentHolder.requireUserId())){
            throw new BusinessException("无权支付他人订单");
        }
        // 已超过支付截止时间的订单不允许再支付，即使延迟关单消息还没消费到
        if (order.getCreateTime() != null
                && !LocalDateTime.now().isBefore(order.getCreateTime().plusMinutes(payTimeoutMinutes))) {
            throw new BusinessException("订单已超过支付时间，无法支付");
        }
        // 添加判断：只有待支付能变成已支付，避免重复回调把已核销订单改回已支付
        if (orderMapper.markPaid(orderId) == 0){
            throw new BusinessException("订单状态不允许支付");
        }
        // 积分规则：1 元 = 1 积分， 类型变成 2 表示消费
        int points = order.getAmount() == null ? 0 : order.getAmount().intValue();
        if(points > 0){
            pointService.add(order.getUserId(), points, 2, "消费返积分");
        }
        // 2. 核销变了，详情页缓存要清掉，否则首页销量还停留在付款前
        Voucher voucher = voucherMapper.selectById(order.getVoucherId());
        if (voucher != null){
            shopCacheService.evict(voucher.getShopId());
        }
    }

    @Override
    public PageVO<OrderVO> pageByUser(Long userId, int page, int pageSize) {
        int pageNum = Math.max(page, 1);
        int size = Math.max(1, Math.min(pageSize, 50));
        Page<VoucherOrder> result = page(new Page<>(pageNum, size),
                Wrappers.<VoucherOrder>lambdaQuery()
                        .eq(VoucherOrder::getUserId, userId)
                        .orderByDesc(VoucherOrder::getCreateTime));
        List<VoucherOrder> records = result.getRecords();
        if(records.isEmpty()){
            PageVO<OrderVO> empty = new PageVO<>();
            empty.setTotal(result.getTotal());
            empty.setPage(result.getCurrent());
            empty.setPageSize(result.getSize());
            empty.setRows(List.of());
            return empty;
        }
        // 批量查询券和门店，避免在循环里面查库
        List<Long> voucherIds = records.stream().map(VoucherOrder::getVoucherId).distinct().toList();
        Map<Long, Voucher> voucherMap = voucherMapper.selectBatchIds(voucherIds).stream()
                .collect(Collectors.toMap(Voucher::getId, Function.identity()));
        List<Long> shopIds = voucherMap.values().stream().map(Voucher::getShopId).distinct().toList();
        Map<Long, Shop> shopMap = shopIds.isEmpty() ? Map.of()
                : shopMapper.selectBatchIds(shopIds).stream()
                .collect(Collectors.toMap(Shop::getId, Function.identity()));
        List<OrderVO> rows = new ArrayList<>(records.size());
        for (VoucherOrder order : records){
            rows.add(toVO(order, voucherMap.get(order.getVoucherId()), shopMap));
        }
        PageVO<OrderVO> vo = new PageVO<>();
        vo.setTotal(result.getTotal());
        vo.setPage(result.getCurrent());
        vo.setPageSize(result.getSize());
        vo.setRows(rows);
        return vo;
    }

    @Override
    public OrderVO detail(Long orderId) {
        VoucherOrder order = getById(orderId);
        if(order == null){
            throw new BusinessException("订单不存在");
        }
        if(!order.getUserId().equals(CurrentHolder.requireUserId())){
            throw new BusinessException("无权查看他人的订单");
        }
        Voucher voucher = voucherMapper.selectById(order.getVoucherId());
        Map<Long, Shop> shopMap = Map.of();
        if(voucher != null){
            Shop shop = shopMapper.selectById(voucher.getShopId());
            if (shop != null){
                shopMap = Map.of(shop.getId(), shop);
            }
        }
        return toVO(order, voucher, shopMap);
    }



    /**
     * 关闭超时未支付订单并回补库存，延迟队列消费者和兜底扫描任务都会调用。
     * 用 closeIfUnpaid 的条件更新保证幂等：并发关单或关单与支付同时发生时只有一方能成功。
     * 一人一单资格不释放，与数据库唯一索引 uk_voucher_user 的语义保持一致。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeTimeout(Long orderId) {
        VoucherOrder order = getById(orderId);
        if (order == null || order.getStatus() == null || order.getStatus() != 1) {
            return false;
        }
        LocalDateTime deadline = order.getCreateTime() == null
                ? null : order.getCreateTime().plusMinutes(payTimeoutMinutes);
        if (deadline == null || LocalDateTime.now().isBefore(deadline)) {
            // 消息提前到达或兜底扫描查到还没到期的订单，不处理
            return false;
        }
        if (orderMapper.closeIfUnpaid(orderId) == 0) {
            // 已经被支付或被其他线程关闭
            return false;
        }
        voucherMapper.increaseStock(order.getVoucherId());

        // 数据库事务提交后再回补 Redis 库存，避免事务回滚导致 Redis 多出库存
        Long voucherId = order.getVoucherId();
        runAfterCommit(() -> restoreRedisStock(voucherId));
        return true;
    }

    private void restoreRedisStock(Long voucherId) {
        try {
            Long result = stringRedisTemplate.execute(
                    RESTORE_STOCK_SCRIPT,
                    List.of(RedisConstants.STOCK_VOUCHER_KEY + voucherId));
            if (result == null || result == 0L) {
                log.warn("Redis 库存键不存在，超时关单未回补库存，需对账 voucherId={}", voucherId);
            }
        } catch (Exception e) {
            log.error("超时关单回补 Redis 库存失败，需对账 voucherId={}", voucherId, e);
        }
    }

    /**
     * 券码规则：只有已支付订单可以出码，一个订单只保留一个有效券码（重复调用返回同一个码），
     * 核销成功后由 VerifyServiceImpl 删除券码映射。
     */
    @Override
    public String issueCode(Long orderId) {
        VoucherOrder order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(CurrentHolder.requireUserId())) {
            throw new BusinessException("无权操作他人订单");
        }
        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BusinessException("只有已支付订单可以出券码");
        }
        String orderCodeKey = RedisConstants.ORDER_CODE_KEY + orderId;
        // 撞码概率极低，但脚本用 SET NX 校验券码，失败就重试三次
        for (int i = 0; i < 3; i++) {
            String code = randomCode();
            String result = stringRedisTemplate.execute(
                    ISSUE_CODE_SCRIPT,
                    List.of(orderCodeKey, RedisConstants.VOUCHER_CODE_KEY + code),
                    String.valueOf(orderId), code, String.valueOf(CODE_TTL.toSeconds()));
            if (result != null) {
                return result;
            }
        }
        throw new BusinessException("券码生成失败，请重试");
    }

    /**
     * 当前存在事务时在提交成功后执行，没有事务就直接执行
     */
    private void runAfterCommit(Runnable task) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
        } else {
            task.run();
        }
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CODE_CHARS[RANDOM.nextInt(CODE_CHARS.length)]);
        }
        return sb.toString();
    }

    private OrderVO toVO(VoucherOrder order, Voucher voucher, Map<Long, Shop> shopMap) {
        OrderVO vo = new OrderVO();
        vo.setId(String.valueOf(order.getId()));
        vo.setVoucherId(String.valueOf(order.getVoucherId()));
        vo.setAmount(order.getAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusDesc(statusDesc(order.getStatus()));
        vo.setCreateTime(order.getCreateTime());
        vo.setPayTime(order.getPayTime());
        vo.setVerifyTime(order.getVerifyTime());
        if (voucher != null) {
            vo.setVoucherTitle(voucher.getTitle());
            vo.setShopId(String.valueOf(voucher.getShopId()));
            Shop shop = shopMap.get(voucher.getShopId());
            if (shop != null) {
                vo.setShopName(shop.getName());
            }
        }
        return vo;
    }

    /** 状态文案放在服务端，前端不再维护一份映射表 */
    private String statusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 1 -> "待支付";
            case 2 -> "已支付";
            case 3 -> "已核销";
            case 4 -> "已关闭";
            default -> "未知";
        };
    }
}
