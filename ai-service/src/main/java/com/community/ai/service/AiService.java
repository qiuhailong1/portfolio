package com.community.ai.service;

import com.community.ai.dto.AiChatRequest;
import com.community.ai.dto.AiChatResponse;
import com.community.ai.dto.BusinessAnalysisRequest;
import com.community.ai.dto.KnowledgeSearchRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

public interface AiService {

    // 普通对话
    AiChatResponse chat(AiChatRequest request);

    // 流式对话 (SSE)
    SseEmitter chatStream(AiChatRequest request);

    // RAG检索增强对话
    AiChatResponse chatWithRag(AiChatRequest request);

    // 知识库搜索
    List<Map<String, Object>> searchKnowledge(KnowledgeSearchRequest request);

    // 业务数据分析
    Map<String, Object> analyzeBusiness(BusinessAnalysisRequest request);

    // 获取会话历史
    List<Map<String, Object>> getConversationHistory(String sessionId);
}
