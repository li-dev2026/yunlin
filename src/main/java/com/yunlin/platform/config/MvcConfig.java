package com.yunlin.platform.config;

import com.yunlin.platform.interceptor.LoginInterceptor;
import com.yunlin.platform.interceptor.RefreshTokenInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：拦截器顺序与跨域
 * <p>顺序很重要：RefreshTokenInterceptor 必须先跑（order 0），LoginInterceptor 才有用户可判断。
 * 顺序写反的典型现象是所有需要登录的接口都返回 401，而在登录接口日志里能看到 token 是正常的。</p>
 */
@Configuration
@RequiredArgsConstructor
public class MvcConfig implements WebMvcConfigurer {

    private final RefreshTokenInterceptor refreshTokenInterceptor;
    private final LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(refreshTokenInterceptor)
                .addPathPatterns("/**")
                .order(0);

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                // 公开接口：验证码、登录、门店与团购的浏览、评价列表、统计、接口文档
                .excludePathPatterns(
                        "/user/code",
                        "/user/login",
                        "/shop/**",
                        "/voucher/**",
                        "/review/**",
                        "/stats/**",
                        "/error",
                        "/doc.html",
                        "/webjars/**",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/favicon.ico")
                .order(1);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 前端 Vite 默认跑在 5173，联调时必须放行，否则浏览器先拦在预检请求
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

}
