package com.community.common.event;

import java.io.Serializable;

public class AnnouncementCreatedEvent implements Serializable {
    private Long announcementId;
    private String title;
    private String content;

    public AnnouncementCreatedEvent() {
    }

    public AnnouncementCreatedEvent(Long announcementId, String title, String content) {
        this.announcementId = announcementId;
        this.title = title;
        this.content = content;
    }

    public Long getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(Long announcementId) {
        this.announcementId = announcementId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}