package com.community.resident.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.common.entity.House;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HouseMapper extends BaseMapper<House> {
}