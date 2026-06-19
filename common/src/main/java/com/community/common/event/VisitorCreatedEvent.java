package com.community.common.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class VisitorCreatedEvent implements Serializable {
    private Long visitorId;
    private Long residentUserId;
    private String visitorName;
    private String accessCode;
    private LocalDateTime visitTime;

    public VisitorCreatedEvent() {
    }

    public VisitorCreatedEvent(Long visitorId, Long residentUserId, String visitorName, String accessCode, LocalDateTime visitTime) {
        this.visitorId = visitorId;
        this.residentUserId = residentUserId;
        this.visitorName = visitorName;
        this.accessCode = accessCode;
        this.visitTime = visitTime;
    }

    public Long getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(Long visitorId) {
        this.visitorId = visitorId;
    }

    public Long getResidentUserId() {
        return residentUserId;
    }

    public void setResidentUserId(Long residentUserId) {
        this.residentUserId = residentUserId;
    }

    public String getVisitorName() {
        return visitorName;
    }

    public void setVisitorName(String visitorName) {
        this.visitorName = visitorName;
    }

    public String getAccessCode() {
        return accessCode;
    }

    public void setAccessCode(String accessCode) {
        this.accessCode = accessCode;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(LocalDateTime visitTime) {
        this.visitTime = visitTime;
    }
}