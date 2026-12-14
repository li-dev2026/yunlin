package com.yunlin.platform.interceptor;

import com.yunlin.platform.common.CurrentHolder;
import com.yunlin.platform.constant.RedisConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * 第一道拦截器：把 token 换成用户，并给 token 续期
 * <p>它永远返回 true，只负责“有 token 就认人”，放不放行由 LoginInterceptor 决定。
 * 这样公开接口也能拿到当前用户，用于展示“已关注”“我的评价”这类个性化状态。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshTokenInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = resolveToken(request);
        if (token == null) {
            return true;
        }
        String key = RedisConstants.LOGIN_TOKEN_KEY + token;
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
        if (entries.isEmpty()) {
            // token 过期或已登出：不报错，交给下一道拦截器判断是否需要登录
            return true;
        }
        Object id = entries.get("id");
        if (id == null) {
            log.warn("token 对应的用户信息缺少 id，key={}", key);
            return true;
        }
        CurrentHolder.setUserId(Long.valueOf(id.toString()));
        CurrentHolder.setToken(token);
        // 滑动续期：每次访问都把 TTL 推回 30 分钟，避免用户正在操作却被踢下线
        stringRedisTemplate.expire(key, RedisConstants.LOGIN_TOKEN_TTL);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // Tomcat 线程会复用，不清理就会出现“上一个用户的数据串到下一个请求”
        CurrentHolder.clear();
    }

    /** 兼容前端两种写法：authorization: xxx 与 authorization: Bearer xxx */
    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader("authorization");
        if (token == null || token.isBlank()) {
            return null;
        }
        if (token.startsWith("Bearer ")) {
            return token.substring(7).trim();
        }
        return token.trim();
    }
}
