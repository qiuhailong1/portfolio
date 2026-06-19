package com.community.ai.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.community.ai.config.SentinelBlockHandler;
import com.community.ai.dto.AiChatRequest;
import com.community.ai.dto.AiChatResponse;
import com.community.ai.dto.BusinessAnalysisRequest;
import com.community.ai.dto.KnowledgeSearchRequest;
import com.community.ai.service.AiService;
import com.community.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    @Autowired
    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    // 普通AI对话
    @PostMapping("/chat")
    @SentinelResource(value = "aiChat",
            blockHandlerClass = SentinelBlockHandler.class,
            blockHandler = "handleBlock")
    public Result<AiChatResponse> chat(@RequestBody AiChatRequest request) {
        return Result.success(aiService.chat(request));
    }

    // 流式AI对话 (SSE)
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody AiChatRequest request) {
        request.setStream(true);
        return aiService.chatStream(request);
    }

    // RAG检索增强对话
    @PostMapping("/chat/rag")
    @SentinelResource(value = "aiChatRag",
            blockHandlerClass = SentinelBlockHandler.class,
            blockHandler = "handleBlock")
    public Result<AiChatResponse> chatWithRag(@RequestBody AiChatRequest request) {
        return Result.success(aiService.chatWithRag(request));
    }

    // 知识库搜索
    @PostMapping("/knowledge/search")
    public Result<List<Map<String, Object>>> searchKnowledge(@RequestBody KnowledgeSearchRequest request) {
        return Result.success(aiService.searchKnowledge(request));
    }

    // 业务数据分析
    @PostMapping("/analyze")
    @SentinelResource(value = "analyzeBusiness",
            blockHandlerClass = SentinelBlockHandler.class,
            blockHandler = "handleBlock")
    public Result<Map<String, Object>> analyzeBusiness(@RequestBody BusinessAnalysisRequest request) {
        return Result.success(aiService.analyzeBusiness(request));
    }

    // 获取会话历史
    @GetMapping("/conversation/{sessionId}")
    public Result<List<Map<String, Object>>> getConversationHistory(@PathVariable String sessionId) {
        return Result.success(aiService.getConversationHistory(sessionId));
    }
}
