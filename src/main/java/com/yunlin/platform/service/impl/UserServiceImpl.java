package com.yunlin.platform.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.dto.LoginFormDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.UserMapper;
import com.yunlin.platform.pojo.User;
import com.yunlin.platform.service.UserService;
import com.yunlin.platform.vo.LoginVO;
import com.yunlin.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final StringRedisTemplate stringRedisTemplate;
    //private final PointService pointService;

    @Override
    public void sendCode(String phone) {
        // 1. 60 秒限流：SETNX 成功才允许发，失败说明刚发过
        String limitKey = RedisConstants.LOGIN_LIMIT_KEY + phone;
        Boolean first = stringRedisTemplate.opsForValue()
                .setIfAbsent(limitKey, "1", RedisConstants.LOGIN_LIMIT_TTL);
        if (!Boolean.TRUE.equals(first)) {
            throw new BusinessException("发送太频繁，请 60 秒后再试");
        }
        // 2. 生成 6 位验证码，写 Redis 2 分钟
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        stringRedisTemplate.opsForValue()
                .set(RedisConstants.LOGIN_CODE_KEY + phone, code, RedisConstants.LOGIN_CODE_TTL);
        // 3. 接短信服务；本地调试直接打日志，演示时从这里抄验证码
        log.info("【云邻】手机号 {} 的验证码是 {}，2 分钟内有效", phone, code);
    }

    @Override
    public LoginVO login(LoginFormDTO form) {
        String phone = form.getPhone();
        String codeKey = RedisConstants.LOGIN_CODE_KEY + phone;
        // 1. 验证码比对：取不到和取到但不一致都算失败，不区分原因，避免被试探
        String cached = stringRedisTemplate.opsForValue().get(codeKey);
        if (cached == null || !cached.equals(form.getCode())) {
            throw new BusinessException("验证码错误或已过期");
        }
        // 2. 校验通过立刻删除，保证一个验证码只能用一次
        stringRedisTemplate.delete(codeKey);

        // 3. 查用户，不存在就自动注册
        User user = getOne(Wrappers.<User>lambdaQuery().eq(User::getPhone, phone), false);
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("云邻用户" + phone.substring(phone.length() - 4));
            user.setRole(1);
            user.setStatus(1);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            save(user);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 4. 生成 token，用户信息写 Hash，30 分钟过期
        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + token;
        Map<String, String> map = new HashMap<>(8);
        map.put("id", String.valueOf(user.getId()));
        map.put("nickname", user.getNickname() == null ? "" : user.getNickname());
        map.put("avatar", user.getAvatar() == null ? "" : user.getAvatar());
        map.put("role", String.valueOf(user.getRole() == null ? 1 : user.getRole()));
        stringRedisTemplate.opsForHash().putAll(tokenKey, map);
        stringRedisTemplate.expire(tokenKey, RedisConstants.LOGIN_TOKEN_TTL);

        // 5. 单端登录：先踢掉旧 token，再记新的映射
        String oldToken = stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_USER_KEY + user.getId());
        if (oldToken != null) {
            stringRedisTemplate.delete(RedisConstants.LOGIN_TOKEN_KEY + oldToken);
        }
        stringRedisTemplate.opsForValue()
                .set(RedisConstants.LOGIN_USER_KEY + user.getId(), token, RedisConstants.LOGIN_TOKEN_TTL);

        // 6. 组装返回
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(String.valueOf(user.getId()));
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public void logout() {
        Long userId = CurrentHolder.requireUserId();
        String token = CurrentHolder.getToken();
        if (token != null) {
            stringRedisTemplate.delete(RedisConstants.LOGIN_TOKEN_KEY + token);
        }
        stringRedisTemplate.delete(RedisConstants.LOGIN_USER_KEY + userId);
    }

    @Override
    public UserVO me() {
        System.out.println(CurrentHolder.getUserId());
        Long userId = CurrentHolder.requireUserId();
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserVO vo = new UserVO();
        vo.setId(String.valueOf(user.getId()));
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        // 积分从流水汇总，不在 user 表冗余
        //vo.setPoints(pointService.total(userId));
        return vo;
    }
}