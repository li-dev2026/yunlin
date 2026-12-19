package com.yunlin.platform.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 文档配置
 * <p>文档 JSON 地址：/v3/api-docs，Knife4j 页面地址：/doc.html。
 * 这里声明 authorization 请求头，需要登录的接口在 Controller 上用 @SecurityRequirement 引用。</p>
 */
@Configuration
public class OpenApiConfig {

    /** 登录令牌安全方案名称，与 Controller 上的 @SecurityRequirement 保持一致 */
    public static final String AUTH_SCHEME = "Authorization";

    @Bean
    public OpenAPI yunlinOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("云邻本地生活服务平台 API")
                        .description("门店浏览、团购抢券、订单、核销、评价、关注、签到积分等接口。"
                                + "需要登录的接口请在请求头携带 authorization（登录接口返回的 token，可直接填 token 或 Bearer token）。")
                        .version("v1.0"))
                .components(new Components()
                        .addSecuritySchemes(AUTH_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("authorization")
                                .description("登录接口返回的 token，支持直接填 token 或 Bearer token")));
    }
}