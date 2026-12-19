package com.yunlin.platform;

import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 接口文档冒烟测试：验证 /v3/api-docs 与 Knife4j 页面可访问，AiController 与访问量字段未进入文档。
 * Redisson 在应用启动时就会连 Redis，这里替换成 Mock，避免测试依赖 Redis。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiDocsSmokeTest {

    @MockitoBean
    private RedissonClient redissonClient;

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    HttpResponse<String> post(String path, String json) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                        .build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    @Test
    void protectedEndpointsRequireLogin() throws Exception {
        HttpResponse<String> seckill = post("/voucher/seckill", "{\"voucherId\":1}");
        assertEquals(401, seckill.statusCode(), "未登录抢券应返回 HTTP 401");
        assertTrue(seckill.body().contains("\"code\":401"));

        HttpResponse<String> review = post("/review", "{\"orderId\":1,\"score\":5,\"content\":\"ok\"}");
        assertEquals(401, review.statusCode(), "未登录发评价应返回 HTTP 401");
        assertTrue(review.body().contains("\"code\":401"));

        HttpResponse<String> admin = post("/admin/shop", "{}");
        assertEquals(401, admin.statusCode(), "未登录访问管理端应返回 HTTP 401");
    }

    @Test
    void docs() throws Exception {
        HttpResponse<String> apiDocs = get("/v3/api-docs");
        assertEquals(200, apiDocs.statusCode());
        String body = apiDocs.body();
        assertTrue(body.contains("/user/login"), "缺少 /user/login");
        assertTrue(body.contains("/shop/page"), "缺少 /shop/page");
        assertTrue(body.contains("/shop/{id}"), "缺少 /shop/{id}");
        assertTrue(body.contains("/order/page"), "缺少 /order/page");
        assertTrue(body.contains("/review/latast"), "缺少 /review/latast");
        assertFalse(body.contains("/ai/ask"), "AiController 不应出现在文档中");
        assertFalse(body.contains("/ai/summary"), "AiController 不应出现在文档中");
        assertFalse(body.contains("\"pv\":"), "访问量字段 pv 不应出现在文档中");
        assertFalse(body.contains("\"uv\":"), "访问量字段 uv 不应出现在文档中");
        assertTrue(body.contains("\"ShopDetailVO\""), "缺少 ShopDetailVO schema");
        assertTrue(body.contains("Authorization"), "缺少 authorization 安全方案");

        HttpResponse<String> docHtml = get("/doc.html");
        assertEquals(200, docHtml.statusCode());
        assertTrue(docHtml.body().contains("Knife4j"));

        HttpResponse<String> swaggerConfig = get("/v3/api-docs/swagger-config");
        assertEquals(200, swaggerConfig.statusCode());
        assertTrue(swaggerConfig.body().contains("/v3/api-docs"));

        HttpResponse<String> css = get("/webjars/knife4j/5/_next/static/css/164d925ff60c7613.css");
        assertEquals(200, css.statusCode());
    }
}