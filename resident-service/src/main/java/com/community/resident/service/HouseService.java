package com.community.resident.service;

import com.community.common.dto.HouseBindDTO;
import com.community.common.entity.House;

import java.util.List;

public interface HouseService {
    void bind(HouseBindDTO dto);
    void unbind(Long houseId);
    House getHouseById(Long houseId);
    List<House> getHousesByUserId(Long userId);
    boolean validateHouse(Long userId, Long houseId);
}