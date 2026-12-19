package com.yunlin.platform.controller;

import com.yunlin.platform.common.Result;
import com.yunlin.platform.dto.AiAskDTO;
import com.yunlin.platform.service.AiService;
import com.yunlin.platform.vo.AiAnswerVO;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 大模型接口
 * 摘要走缓存（7天），问答不缓存但带超级降级：模型挂了也要返回一句兜底文案，不能让详情页白屏
 */
@Hidden
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    // 门店评价摘要，同一个门店7天只调用一次模型
    @GetMapping("/summary/{shopId}")
    public Result<String> summary(@PathVariable Long shopId){
        return Result.ok(aiService.summary(shopId));
    }

    // 门店问答，问题限制在 200 字，控制单次成本
    @PostMapping("/ask")
    public Result<AiAnswerVO> ask(@Valid @RequestBody AiAskDTO dto){
        return Result.ok(aiService.ask(dto));
    }
}
