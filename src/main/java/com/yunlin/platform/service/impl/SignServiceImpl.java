package com.yunlin.platform.service.impl;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.mapper.SignRecordMapper;
import com.yunlin.platform.pojo.SignRecord;
import com.yunlin.platform.service.PointService;
import com.yunlin.platform.service.SignService;
import com.yunlin.platform.vo.SignVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * SignService实现
 * 签到用位图：一个用户一个月最多31位，只占4字节，比一行数据要省很多内存，连续签到天数也能往回数到
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignServiceImpl implements SignService {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    // 连续签到天数往回数 60 天，能够覆盖跨月的情况
    private static final int MAX_COUNT_DAYS = 60;

    /** 每天签到 5 积分 */
    private static final int SIGN_POINTS = 5;

    private final SignRecordMapper signRecordMapper;
    private final PointService pointService;
    private final StringRedisTemplate stringRedisTemplate;
    @Override
    public SignVO sign() {
        Long userId = CurrentHolder.requireUserId();
        LocalDate today = LocalDate.now();
        String key = keyOf(userId, today);

        // SETBIT 返回的是这一位原来的值；false 说明今天之前没签到过
        Boolean alreadySigned = stringRedisTemplate.opsForValue()
                .setBit(key, today.getDayOfMonth() - 1L, true);
        stringRedisTemplate.expire(key, RedisConstants.SIGN_TTL);

        if (Boolean.FALSE.equals(alreadySigned)) {
            SignRecord record = new SignRecord();
            record.setUserId(userId);
            record.setSignDate(today);
            record.setPoints(SIGN_POINTS);
            record.setCreateTime(LocalDateTime.now());
            try {
                signRecordMapper.insert(record);
                pointService.add(userId, SIGN_POINTS, 1, "每日签到");
            } catch (DuplicateKeyException e) {
                // uk_user_date 兜底：并发重复签到只记一次
                log.debug("重复签到 userId={} date={}", userId, today);
            }
        }
        return status();
    }

    @Override
    public SignVO status() {
        Long userId = CurrentHolder.requireUserId();
        LocalDate today = LocalDate.now();
        String key = keyOf(userId, today);

        boolean signedToday = Boolean.TRUE.equals(
                stringRedisTemplate.opsForValue().getBit(key, today.getDayOfMonth() - 1L));

        // 今天没签就从昨天开始往回数，这样展示的是"上次连续"而不是直接归零
        int continuous = 0;
        LocalDate cursor = signedToday ? today : today.minusDays(1);
        while (continuous < MAX_COUNT_DAYS) {
            boolean signed = Boolean.TRUE.equals(
                    stringRedisTemplate.opsForValue().getBit(keyOf(userId, cursor), cursor.getDayOfMonth() - 1L));
            if (!signed) {
                break;
            }
            continuous++;
            cursor = cursor.minusDays(1);
        }

        List<Boolean> calendar = new ArrayList<>(today.lengthOfMonth());
        for (int day = 1; day <= today.lengthOfMonth(); day++) {
            calendar.add(Boolean.TRUE.equals(
                    stringRedisTemplate.opsForValue().getBit(key, day - 1L)));
        }

        SignVO vo = new SignVO();
        vo.setSignedToday(signedToday);
        vo.setContinuousDays(continuous);
        vo.setTotalPoints(pointService.total(userId));
        vo.setCalendar(calendar);
        return vo;
    }
    /** 一个月一个键：sign:{userId}:{yyyyMM}，跨月时靠 keyOf(cursor) 自动切到上个月 */
    private String keyOf(Long userId, LocalDate date) {
        return RedisConstants.SIGN_KEY + userId + ":" + date.format(MONTH_FORMAT);
    }
}
