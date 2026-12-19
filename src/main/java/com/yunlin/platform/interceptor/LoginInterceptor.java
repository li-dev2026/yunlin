package com.yunlin.platform.interceptor;

import com.yunlin.platform.common.CurrentHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 第二道拦截器：需要登录的接口没有用户就直接挡掉
 * <p>这里手写 JSON 而不注入 ObjectMapper，是为了让第一版就能跑起来，
 * 不依赖 Jackson 在 Boot 4 里的版本差异。</p>
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 跨域预检请求不带 token，直接放行交给 Spring 的 CORS 处理
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (CurrentHolder.getUserId() != null) {
            return true;
        }
        // 团购与评价只有查询接口公开，抢券 POST /voucher/seckill 和发评价 POST /review 必须登录
        if (isPublicGetRequest(request)) {
            return true;
        }
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"msg\":\"请先登录\",\"data\":null}");
        return false;
    }

    private boolean isPublicGetRequest(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        if (uri.startsWith("/voucher/list/") || uri.matches("^/voucher/\\d+$")) {
            return true;
        }
        return "/review/page".equals(uri) || "/review/latast".equals(uri);
    }
}
