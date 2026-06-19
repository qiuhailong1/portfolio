package com.community.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class RepairSubmitDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotNull(message = "房屋ID不能为空")
    private Long houseId;
    @NotBlank(message = "报修标题不能为空")
    private String title;
    @NotBlank(message = "报修描述不能为空")
    private String description;
    private String images;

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

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }
}