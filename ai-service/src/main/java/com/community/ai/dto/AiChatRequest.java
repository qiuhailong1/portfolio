package com.community.ai.dto;

import java.util.List;

public class AiChatRequest {
    private String userId;
    private String sessionId;
    private String message;
    private List<MessageHistory> history;
    private boolean stream = false;

    public static class MessageHistory {
        private String role;   // user / assistant / system
        private String content;
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<MessageHistory> getHistory() { return history; }
    public void setHistory(List<MessageHistory> history) { this.history = history; }
    public boolean isStream() { return stream; }
    public void setStream(boolean stream) { this.stream = stream; }
}
