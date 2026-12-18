package com.yunlin.platform.service.impl;

import com.yunlin.platform.constant.RedisConstants;
import com.yunlin.platform.dto.AiAskDTO;
import com.yunlin.platform.exception.BusinessException;
import com.yunlin.platform.mapper.ReviewMapper;
import com.yunlin.platform.mapper.ShopMapper;
import com.yunlin.platform.mapper.VoucherMapper;
import com.yunlin.platform.pojo.Review;
import com.yunlin.platform.pojo.Shop;
import com.yunlin.platform.pojo.Voucher;
import com.yunlin.platform.service.AiService;
import com.yunlin.platform.vo.AiAnswerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * AiService 实现
 * <p>直接用 JDK 的 HttpClient 调 OpenAI 兼容接口，不引第三方 SDK：
 * 换供应商只改 base-url 和 model，代码一行不动。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {


    @Override
    public String summary(Long shopId) {
        return "";
    }

    @Override
    public AiAnswerVO ask(AiAskDTO dto) {
        return null;
    }
}
