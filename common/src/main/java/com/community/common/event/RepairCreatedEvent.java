package com.community.common.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RepairCreatedEvent implements Serializable {
    private Long orderId;
    private Long userId;
    private Long houseId;
    private String title;
    private String description;
    private LocalDateTime createTime;

    public RepairCreatedEvent() {
    }

    public RepairCreatedEvent(Long orderId, Long userId, Long houseId, String title, String description, LocalDateTime createTime) {
        this.orderId = orderId;
        this.userId = userId;
        this.houseId = houseId;
        this.title = title;
        this.description = description;
        this.createTime = createTime;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getHouseId() {
        return houseId;
    }

    public void setHouseId(Long houseId) {
        this.houseId = houseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}