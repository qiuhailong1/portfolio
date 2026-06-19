package com.community.resident.controller;

import com.community.common.dto.HouseBindDTO;
import com.community.common.entity.House;
import com.community.common.result.Result;
import com.community.resident.service.HouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resident/house")
public class HouseController {

    @Autowired
    private HouseService houseService;

    @PostMapping("/bind")
    public Result<Void> bind(@RequestBody HouseBindDTO dto) {
        houseService.bind(dto);
        return Result.success();
    }

    @DeleteMapping("/unbind/{houseId}")
    public Result<Void> unbind(@PathVariable Long houseId) {
        houseService.unbind(houseId);
        return Result.success();
    }

    @GetMapping("/{houseId}")
    public Result<House> getHouseById(@PathVariable Long houseId) {
        House house = houseService.getHouseById(houseId);
        return Result.success(house);
    }

    @GetMapping("/list")
    public Result<List<House>> getHousesByUserId(@RequestParam Long userId) {
        List<House> list = houseService.getHousesByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/validate")
    public Result<Boolean> validateHouse(@RequestParam Long userId,
                                         @RequestParam Long houseId) {
        boolean valid = houseService.validateHouse(userId, houseId);
        return Result.success(valid);
    }
}