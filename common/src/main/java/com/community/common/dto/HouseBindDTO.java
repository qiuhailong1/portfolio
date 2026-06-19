package com.community.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class HouseBindDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotBlank(message = "楼栋不能为空")
    private String building;
    @NotBlank(message = "单元不能为空")
    private String unit;
    @NotBlank(message = "房间号不能为空")
    private String roomNumber;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}