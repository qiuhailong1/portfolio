package com.community.ai.dto;

public class BusinessAnalysisRequest {
    private String analysisType;  // repair-trend / visitor-stats / overview
    private String startDate;
    private String endDate;

    public String getAnalysisType() { return analysisType; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
}
