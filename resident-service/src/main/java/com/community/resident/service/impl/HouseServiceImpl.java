package com.community.resident.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.dto.HouseBindDTO;
import com.community.common.entity.House;
import com.community.resident.mapper.HouseMapper;
import com.community.resident.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HouseServiceImpl implements HouseService {

    @Autowired
    private HouseMapper houseMapper;

    @Override
    public void bind(HouseBindDTO dto) {
        House house = new House();
        house.setUserId(dto.getUserId());
        house.setBuilding(dto.getBuilding());
        house.setUnit(dto.getUnit());
        house.setRoomNumber(dto.getRoomNumber());
        house.setStatus(1);
        houseMapper.insert(house);
    }

    @Override
    public void unbind(Long houseId) {
        House house = new House();
        house.setId(houseId);
        house.setStatus(0);
        houseMapper.updateById(house);
    }

    @Override
    public House getHouseById(Long houseId) {
        return houseMapper.selectById(houseId);
    }

    @Override
    public List<House> getHousesByUserId(Long userId) {
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(House::getUserId, userId)
               .eq(House::getStatus, 1);
        return houseMapper.selectList(wrapper);
    }

    @Override
    public boolean validateHouse(Long userId, Long houseId) {
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(House::getId, houseId)
               .eq(House::getUserId, userId)
               .eq(House::getStatus, 1);
        return houseMapper.selectCount(wrapper) > 0;
    }
}