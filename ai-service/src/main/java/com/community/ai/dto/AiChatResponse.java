package com.community.ai.dto;

import java.util.List;

public class AiChatResponse {
    private String sessionId;
    private String content;
    private List<FunctionCallResult> functionCalls;

    public static class FunctionCallResult {
        private String name;
        private String result;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<FunctionCallResult> getFunctionCalls() { return functionCalls; }
    public void setFunctionCalls(List<FunctionCallResult> functionCalls) { this.functionCalls = functionCalls; }
}
