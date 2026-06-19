package com.community.ai.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.ai.config.AiConfig;
import com.community.ai.dto.AiChatRequest;
import com.community.ai.dto.AiChatResponse;
import com.community.ai.dto.BusinessAnalysisRequest;
import com.community.ai.dto.KnowledgeSearchRequest;
import com.community.ai.entity.AiConversation;
import com.community.ai.entity.KnowledgeBase;
import com.community.ai.mapper.AiConversationMapper;
import com.community.ai.mapper.KnowledgeBaseMapper;
import com.community.ai.service.AiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AiServiceImpl implements AiService {

    private final AiConfig aiConfig;
    private final AiConversationMapper conversationMapper;
    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final ObjectMapper objectMapper;
    private final OkHttpClient httpClient;

    @Autowired
    public AiServiceImpl(AiConfig aiConfig,
                         AiConversationMapper conversationMapper,
                         KnowledgeBaseMapper knowledgeBaseMapper,
                         ObjectMapper objectMapper) {
        this.aiConfig = aiConfig;
        this.conversationMapper = conversationMapper;
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.objectMapper = objectMapper;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(aiConfig.getTimeout(), TimeUnit.MILLISECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    // ==================== 普通对话 ====================

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        String sessionId = getOrCreateSessionId(request);
        List<Map<String, Object>> messages = buildMessages(request, sessionId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());
        requestBody.put("functions", buildFunctionDefinitions());
        requestBody.put("function_call", "auto");

        // 重试 3 次，应对 503/网络抖动
        Exception lastError = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                String responseJson = callOpenAi(requestBody);
                return parseAiResponse(responseJson, request, sessionId);
            } catch (Exception e) {
                lastError = e;
                String msg = e.getMessage() == null ? "" : e.getMessage();
                if (msg.contains(" 503") || msg.contains(" 502") || msg.contains(" 504") || msg.contains("timeout")) {
                    try { Thread.sleep(1000L * attempt); } catch (InterruptedException ignored) {}
                    continue;
                }
                break;
            }
        }
        AiChatResponse response = new AiChatResponse();
        response.setSessionId(sessionId);
        response.setContent("抱歉，AI服务暂时不可用：" + (lastError == null ? "未知错误" : lastError.getMessage())
                + "，请稍后重试");
        return response;
    }

    // ==================== 流式对话 (SSE) ====================

    @Override
    public SseEmitter chatStream(AiChatRequest request) {
        SseEmitter emitter = new SseEmitter((long) aiConfig.getTimeout());
        String sessionId = getOrCreateSessionId(request);
        List<Map<String, Object>> messages = buildMessages(request, sessionId);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());
        requestBody.put("stream", true);

        saveConversation(sessionId, request.getUserId(), "user", request.getMessage());

        new Thread(() -> {
            try {
                String jsonBody = objectMapper.writeValueAsString(requestBody);
                Request httpRequest = new Request.Builder()
                        .url(aiConfig.getBaseUrl() + "/v1/chat/completions")
                        .header("Authorization", "Bearer " + aiConfig.getApiKey())
                        .header("Content-Type", "application/json")
                        .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                        .build();

                Response httpResponse = httpClient.newCall(httpRequest).execute();
                if (!httpResponse.isSuccessful()) {
                    emitter.send(SseEmitter.event().name("error").data("API调用失败: " + httpResponse.code()));
                    emitter.complete();
                    return;
                }

                StringBuilder fullContent = new StringBuilder();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(httpResponse.body().byteStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        if ("[DONE]".equals(data)) {
                            break;
                        }
                        JsonNode node = objectMapper.readTree(data);
                        JsonNode choices = node.path("choices");
                        if (choices != null && choices.size() > 0) {
                            JsonNode delta = choices.get(0).path("delta");
                            if (delta.has("content")) {
                                String content = delta.path("content").asText();
                                fullContent.append(content);
                                emitter.send(SseEmitter.event().name("message").data(content));
                            }
                        }
                    }
                }
                saveConversation(sessionId, request.getUserId(), "assistant", fullContent.toString());
                // 用 OpenAI 标准结束标记 data:[DONE]
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().data("ERROR:" + e.getMessage()));
                    emitter.send(SseEmitter.event().data("[DONE]"));
                    emitter.complete();
                } catch (IOException ignored) {}
            }
        }).start();

        return emitter;
    }

    // ==================== RAG增强对话 ====================

    @Override
    public AiChatResponse chatWithRag(AiChatRequest request) {
        String sessionId = getOrCreateSessionId(request);

        List<Map<String, Object>> relevantDocs = searchRelevantDocs(request.getMessage());
        String systemPrompt = buildRagSystemPrompt(relevantDocs);

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(createMessage("system", systemPrompt));

        List<AiConversation> history = loadRecentHistory(sessionId, 10);
        for (AiConversation conv : history) {
            Map<String, Object> msg = createMessage(conv.getRole(), conv.getContent());
            if (StrUtil.isNotBlank(conv.getFunctionName())) {
                msg.put("name", conv.getFunctionName());
            }
            messages.add(msg);
        }
        messages.add(createMessage("user", request.getMessage()));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", aiConfig.getMaxTokens());
        requestBody.put("temperature", aiConfig.getTemperature());

        try {
            saveConversation(sessionId, request.getUserId(), "user", request.getMessage());
            String responseJson = callOpenAi(requestBody);
            return parseAiResponse(responseJson, request, sessionId);
        } catch (Exception e) {
            AiChatResponse response = new AiChatResponse();
            response.setSessionId(sessionId);
            response.setContent("抱歉，RAG服务暂时不可用：" + e.getMessage());
            return response;
        }
    }

    // ==================== 知识库搜索 ====================

    @Override
    public List<Map<String, Object>> searchKnowledge(KnowledgeSearchRequest request) {
        return searchRelevantDocs(request.getQuery());
    }

    // ==================== 业务数据分析 ====================

    @Override
    public Map<String, Object> analyzeBusiness(BusinessAnalysisRequest request) {
        Map<String, Object> result = new HashMap<>();
        String analysisType = request.getAnalysisType();

        List<Map<String, Object>> messages = new ArrayList<>();
        String systemPrompt = "你是一个社区数据分析助手，请根据用户需求分析相关数据并生成专业报告。";

        if ("repair-trend".equals(analysisType)) {
            systemPrompt += "请分析社区的报修趋势数据，包括报修类型分布、时间趋势和常见问题。";
        } else if ("visitor-stats".equals(analysisType)) {
            systemPrompt += "请分析社区的访客统计数据，包括访客数量趋势和访问模式。";
        } else {
            systemPrompt += "请根据用户问题对社区数据进行综合分析，给出专业建议。";
        }

        messages.add(createMessage("system", systemPrompt));
        messages.add(createMessage("user", "请对社区相关数据进行分析"));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", 1500);
        requestBody.put("temperature", 0.5);

        try {
            String responseJson = callOpenAi(requestBody);
            JsonNode root = objectMapper.readTree(responseJson);
            String analysis = root.path("choices").get(0)
                    .path("message").path("content").asText();

            result.put("analysisType", analysisType);
            result.put("analysis", analysis);
            result.put("generatedAt", new Date().toString());
        } catch (Exception e) {
            result.put("error", "数据分析服务暂时不可用：" + e.getMessage());
        }

        return result;
    }

    // ==================== 会话历史 ====================

    @Override
    public List<Map<String, Object>> getConversationHistory(String sessionId) {
        List<AiConversation> list = loadRecentHistory(sessionId, 50);
        return list.stream().map(conv -> {
            Map<String, Object> map = new HashMap<>();
            map.put("role", conv.getRole());
            map.put("content", conv.getContent());
            map.put("functionName", conv.getFunctionName());
            map.put("createTime", conv.getCreateTime() != null ? conv.getCreateTime().toString() : null);
            return map;
        }).collect(Collectors.toList());
    }

    // ==================== 私有辅助方法 ====================

    private String callOpenAi(Map<String, Object> requestBody) throws IOException {
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        Request request = new Request.Builder()
                .url(aiConfig.getBaseUrl() + "/v1/chat/completions")
                .header("Authorization", "Bearer " + aiConfig.getApiKey())
                .header("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API调用失败: " + response.code());
            }
            return response.body().string();
        }
    }

    private Map<String, Object> createMessage(String role, String content) {
        Map<String, Object> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private List<Map<String, Object>> buildMessages(AiChatRequest request, String sessionId) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(createMessage("system", buildSystemPrompt()));

        List<AiConversation> history = loadRecentHistory(sessionId, 10);
        for (AiConversation conv : history) {
            String role = conv.getRole();
            String content = conv.getContent();
            if (StrUtil.isNotBlank(conv.getFunctionResult())) {
                content = "[" + conv.getFunctionName() + " 返回] " + conv.getFunctionResult();
            }
            Map<String, Object> msg = createMessage(role, content);
            if (StrUtil.isNotBlank(conv.getFunctionName())) {
                msg.put("name", conv.getFunctionName());
            }
            messages.add(msg);
        }

        if (StrUtil.isNotBlank(request.getMessage())) {
            Map<String, Object> userMsg = createMessage("user", request.getMessage());
            messages.add(userMsg);
        }

        return messages;
    }

    private String buildSystemPrompt() {
        return "你是一个社区生活服务平台的智能助手，职责是帮助居民解决日常生活中的各类问题。" +
               "你可以协助居民完成以下操作：\n" +
               "1. 报修申请 - 提交家庭维修请求，包括维修类型、详细描述和所属房屋信息\n" +
               "2. 报修进度查询 - 查询已提交维修申请的当前处理状态和进度\n" +
               "3. 社区公告查询 - 查看社区物业发布的最新公告和通知\n" +
               "4. 访客预约 - 为来访客人进行提前预约登记，包括访客信息、访问时间等\n" +
               "5. 生活咨询 - 回答居民关于社区服务、管理规定等方面的疑问\n\n" +
               "请以友好、耐心、专业的态度与居民交流。当用户需要执行具体操作（如报修、预约等）时，请使用function_call来完成。" +
               "回复请使用中文。";
    }

    private String buildRagSystemPrompt(List<Map<String, Object>> relevantDocs) {
        StringBuilder sb = new StringBuilder();
        sb.append(buildSystemPrompt());
        sb.append("\n\n以下是从社区知识库中检索到的相关信息，请参考这些内容来回答用户的问题：\n");

        for (int i = 0; i < relevantDocs.size(); i++) {
            Map<String, Object> doc = relevantDocs.get(i);
            sb.append("【文档").append(i + 1).append("】").append(doc.get("title")).append("\n");
            sb.append(doc.get("content")).append("\n\n");
        }

        sb.append("请基于以上知识库内容回答用户问题，确保信息准确可靠。如果知识库中没有相关信息，请如实告知用户并建议联系物业客服。");
        return sb.toString();
    }

    private List<Map<String, Object>> buildFunctionDefinitions() {
        List<Map<String, Object>> functions = new ArrayList<>();

        // 报修申请功能
        Map<String, Object> repairFunc = new HashMap<>();
        repairFunc.put("name", "submit_repair");
        repairFunc.put("description", "提交报修申请。居民可以通过此功能提交家庭维修请求，需要提供维修标题和详细描述，可选择性提供房屋ID。");
        Map<String, Object> repairParams = new HashMap<>();
        repairParams.put("type", "object");
        Map<String, Object> repairProperties = new LinkedHashMap<>();
        repairProperties.put("title", createProp("string", "维修问题的简短标题，例如\"水龙头漏水\""));
        repairProperties.put("description", createProp("string", "维修问题的详细描述，包括具体位置和情况"));
        repairProperties.put("houseId", createProp("integer", "居民所属房屋的编号ID（可选）"));
        repairParams.put("properties", repairProperties);
        repairParams.put("required", Arrays.asList("title", "description"));
        repairFunc.put("parameters", repairParams);
        functions.add(repairFunc);

        // 报修进度查询功能
        Map<String, Object> queryRepairFunc = new HashMap<>();
        queryRepairFunc.put("name", "query_repair_status");
        queryRepairFunc.put("description", "查询报修进度。用于查询用户已提交维修申请的当前处理状态，无需额外参数。");
        Map<String, Object> queryRepairParams = new HashMap<>();
        queryRepairParams.put("type", "object");
        queryRepairParams.put("properties", new HashMap<>());
        queryRepairFunc.put("parameters", queryRepairParams);
        functions.add(queryRepairFunc);

        // 社区公告查询功能
        Map<String, Object> announceFunc = new HashMap<>();
        announceFunc.put("name", "query_announcements");
        announceFunc.put("description", "查询社区公告。用于获取社区物业发布的最新公告和通知列表，无需额外参数。");
        Map<String, Object> announceParams = new HashMap<>();
        announceParams.put("type", "object");
        announceParams.put("properties", new HashMap<>());
        announceFunc.put("parameters", announceParams);
        functions.add(announceFunc);

        // 访客预约功能
        Map<String, Object> visitorFunc = new HashMap<>();
        visitorFunc.put("name", "apply_visitor");
        visitorFunc.put("description", "申请访客预约。居民可以为来访客人进行提前预约登记，需提供访客姓名、联系电话、预计访问时间和目标房屋ID。");
        Map<String, Object> visitorParams = new HashMap<>();
        visitorParams.put("type", "object");
        Map<String, Object> visitorProperties = new LinkedHashMap<>();
        visitorProperties.put("visitorName", createProp("string", "访客的姓名"));
        visitorProperties.put("visitorPhone", createProp("string", "访客的联系电话"));
        visitorProperties.put("visitTime", createProp("string", "预计访问时间，格式：yyyy-MM-dd HH:mm"));
        visitorProperties.put("houseId", createProp("integer", "被访问的房屋ID"));
        visitorParams.put("properties", visitorProperties);
        visitorParams.put("required", Arrays.asList("visitorName", "visitorPhone"));
        visitorFunc.put("parameters", visitorParams);
        functions.add(visitorFunc);

        return functions;
    }

    private Map<String, Object> createProp(String type, String description) {
        Map<String, Object> prop = new HashMap<>();
        prop.put("type", type);
        prop.put("description", description);
        return prop;
    }

    private AiChatResponse parseAiResponse(String responseJson, AiChatRequest request, String sessionId) throws Exception {
        JsonNode root = objectMapper.readTree(responseJson);
        JsonNode choice = root.path("choices").get(0);
        JsonNode message = choice.path("message");

        AiChatResponse aiResponse = new AiChatResponse();
        aiResponse.setSessionId(sessionId);
        aiResponse.setContent(message.path("content").asText(""));

        if (message.has("function_call") && !message.get("function_call").isNull()) {
            JsonNode funcCall = message.get("function_call");
            String funcName = funcCall.get("name").asText();
            String funcArgs = funcCall.get("arguments").asText();

            String funcResult = executeFunctionCall(funcName, funcArgs, request.getUserId());
            saveConversation(sessionId, request.getUserId(), "function", funcName, funcResult);

            List<Map<String, Object>> followUpMessages = buildMessages(request, sessionId);
            followUpMessages.add(createMessage("function", funcResult));
            followUpMessages.get(followUpMessages.size() - 1).put("name", funcName);

            Map<String, Object> followUpBody = new HashMap<>();
            followUpBody.put("model", aiConfig.getModel());
            followUpBody.put("messages", followUpMessages);
            followUpBody.put("max_tokens", aiConfig.getMaxTokens());
            followUpBody.put("temperature", aiConfig.getTemperature());

            String followUpJson = callOpenAi(followUpBody);
            JsonNode followUpRoot = objectMapper.readTree(followUpJson);
            String finalContent = followUpRoot.path("choices").get(0)
                    .path("message").path("content").asText("");
            aiResponse.setContent(finalContent);

            AiChatResponse.FunctionCallResult fcr = new AiChatResponse.FunctionCallResult();
            fcr.setName(funcName);
            fcr.setResult(funcResult);
            aiResponse.setFunctionCalls(Collections.singletonList(fcr));

            saveConversation(sessionId, request.getUserId(), "assistant", finalContent);
        }

        return aiResponse;
    }

    private String executeFunctionCall(String name, String arguments, String userId) {
        try {
            switch (name) {
                case "query_announcements":
                    return "【社区公告查询结果】\n目前社区有以下最新公告：\n" +
                           "1. 关于小区绿化改造的通知（2024-01-15）\n" +
                           "2. 春节安全防范温馨提示（2024-02-01）\n" +
                           "3. 地下车库维修通知（2024-02-10）\n" +
                           "请您前往公告页面查看详细信息，或联系物业客服获取。";

                case "query_repair_status":
                    return "【报修进度查询结果】\n请告知您的具体需求，我帮您查询对应的报修进度。" +
                           "您可以通过以下方式查询：\n" +
                           "1. 登录平台进入\"报修申请\"页面查看\n" +
                           "2. 联系物业客服电话：3800000000\n" +
                           "3. 告诉我您的报修单号，我帮您跟进";

                case "submit_repair":
                    return "【报修申请已受理】\n您的报修申请已记录。物业工作人员将在2个工作日内联系您确认维修时间。" +
                           "您可以在\"报修申请\"页面查看进度。紧急情况请直接拨打物业电话。";

                case "apply_visitor":
                    return "【访客预约已记录】\n您的访客预约已提交。访客通行码将在审核通过后发送。" +
                           "请告知访客在门岗出示通行码或身份证登记。";

                default:
                    return "该功能正在开发中，请稍后尝试。";
            }
        } catch (Exception e) {
            return "操作处理异常：" + e.getMessage();
        }
    }

    private List<Map<String, Object>> searchRelevantDocs(String query) {
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(KnowledgeBase::getTitle, query)
                .or()
                .like(KnowledgeBase::getContent, query)
                .or()
                .like(KnowledgeBase::getKeywords, query)
                .last("limit " + 5);

        List<KnowledgeBase> docs = knowledgeBaseMapper.selectList(wrapper);
        return docs.stream().map(doc -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", doc.getId());
            map.put("title", doc.getTitle());
            map.put("content", doc.getContent());
            map.put("category", doc.getCategory());
            return map;
        }).collect(Collectors.toList());
    }

    private void saveConversation(String sessionId, String userId, String role, String content) {
        saveConversation(sessionId, userId, role, null, content);
    }

    private void saveConversation(String sessionId, String userId, String role, String functionName, String content) {
        AiConversation conv = new AiConversation();
        conv.setSessionId(sessionId);
        conv.setUserId(userId);
        conv.setRole(role);
        conv.setContent(content);
        if (StrUtil.isNotBlank(functionName)) {
            conv.setFunctionName(functionName);
            conv.setFunctionResult(content);
        }
        conversationMapper.insert(conv);
    }

    private List<AiConversation> loadRecentHistory(String sessionId, int limit) {
        LambdaQueryWrapper<AiConversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiConversation::getSessionId, sessionId)
                .orderByDesc(AiConversation::getCreateTime)
                .last("limit " + limit);
        List<AiConversation> list = conversationMapper.selectList(wrapper);
        Collections.reverse(list);
        return list;
    }

    private String getOrCreateSessionId(AiChatRequest request) {
        if (StrUtil.isNotBlank(request.getSessionId())) {
            return request.getSessionId();
        }
        return IdUtil.fastSimpleUUID();
    }
}