package com.community.ai.dto;

public class KnowledgeSearchRequest {
    private String query;
    private int topK = 5;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public int getTopK() { return topK; }
    public void setTopK(int topK) { this.topK = topK; }
}
