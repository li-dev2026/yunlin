package com.yunlin.platform.test;

import com.yunlin.platform.constant.RedisConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@SpringBootTest
public class GenTokenTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final int START_USER_ID = 100;
    private static final int USER_COUNT = 200;

    @Test
    void generate() throws Exception {
        List<String> tokenLines = new ArrayList<>();

        for (int i = 0; i < USER_COUNT; i++) {
            Long userId = (long) (START_USER_ID + i);
            String nickname = "压测用户" + userId;

            // 生成 token
            String token = UUID.randomUUID()
                    .toString()
                    .replace("-", "");

            // 1. login:token:{token} -> 用户信息 Hash
            String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + token;
            Map<String, String> userInfo = new HashMap<>(8);
            userInfo.put("id", String.valueOf(userId));
            userInfo.put("nickname", nickname);
            userInfo.put("avatar", "");
            userInfo.put("role", "1");

            stringRedisTemplate.opsForHash().putAll(tokenKey, userInfo);
            stringRedisTemplate.expire(
                    tokenKey,
                    RedisConstants.LOGIN_TOKEN_TTL
            );

            // 2. login:user:{userId} -> 当前 token
            String userKey = RedisConstants.LOGIN_USER_KEY + userId;

            // 如果这些测试编号已有映射，只删除其旧 token，不操作数据库
            String oldToken = stringRedisTemplate.opsForValue().get(userKey);
            if (oldToken != null) {
                stringRedisTemplate.delete(
                        RedisConstants.LOGIN_TOKEN_KEY + oldToken
                );
            }

            stringRedisTemplate.opsForValue().set(
                    userKey,
                    token,
                    RedisConstants.LOGIN_TOKEN_TTL
            );

            tokenLines.add(token);
        }

        Path tokenFile = Path.of("tokens.csv");
        Files.write(tokenFile, tokenLines);

        System.out.println("Redis 测试登录态写入完成");
        System.out.println("用户编号：" + START_USER_ID
                + "～" + (START_USER_ID + USER_COUNT - 1));
        System.out.println("Token 数量：" + tokenLines.size());
        System.out.println("Token 文件：" + tokenFile.toAbsolutePath());
    }
}
