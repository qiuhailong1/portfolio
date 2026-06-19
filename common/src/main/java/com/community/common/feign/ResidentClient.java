package com.community.common.feign;

import com.community.common.entity.House;
import com.community.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "resident-service", path = "/api/resident")
public interface ResidentClient {

    @GetMapping("/house/{houseId}")
    Result<House> getHouseById(@PathVariable("houseId") Long houseId);

    @GetMapping("/house/list")
    Result<List<House>> getHousesByUserId(@RequestParam("userId") Long userId);

    @GetMapping("/house/validate")
    Result<Boolean> validateHouse(@RequestParam("userId") Long userId,
                                   @RequestParam("houseId") Long houseId);
}