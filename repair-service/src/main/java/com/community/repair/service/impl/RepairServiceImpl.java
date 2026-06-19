package com.community.repair.service.impl;

import com.community.common.dto.RepairAssignDTO;
import com.community.common.dto.RepairSubmitDTO;
import com.community.common.entity.RepairOrder;
import com.community.common.event.RepairCreatedEvent;
import com.community.common.feign.ResidentClient;
import com.community.common.result.Result;
import com.community.repair.mapper.RepairOrderMapper;
import com.community.repair.service.RepairService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairServiceImpl implements RepairService {

    private final RepairOrderMapper repairOrderMapper;
    private final ResidentClient residentClient;
    private final StreamBridge streamBridge;

    @Autowired
    public RepairServiceImpl(RepairOrderMapper repairOrderMapper, ResidentClient residentClient, StreamBridge streamBridge) {
        this.repairOrderMapper = repairOrderMapper;
        this.residentClient = residentClient;
        this.streamBridge = streamBridge;
    }

    @Override
    public RepairOrder submit(RepairSubmitDTO dto) {
        Result<Boolean> result = residentClient.validateHouse(dto.getUserId(), dto.getHouseId());
        if (result == null || result.getData() == null || !result.getData()) {
            return null;
        }

        RepairOrder order = new RepairOrder();
        order.setUserId(dto.getUserId());
        order.setHouseId(dto.getHouseId());
        order.setTitle(dto.getTitle());
        order.setDescription(dto.getDescription());
        order.setImages(dto.getImages());
        order.setStatus("PENDING");
        repairOrderMapper.insert(order);

        RepairCreatedEvent event = new RepairCreatedEvent();
        event.setOrderId(order.getId());
        event.setUserId(order.getUserId());
        event.setHouseId(order.getHouseId());
        event.setTitle(order.getTitle());
        event.setDescription(order.getDescription());
        event.setCreateTime(order.getCreateTime());
        streamBridge.send("repairCreated-out-0", event);

        return order;
    }

    @Override
    public RepairOrder getOrderById(Long orderId) {
        return repairOrderMapper.selectById(orderId);
    }

    @Override
    public List<RepairOrder> getUserOrders(Long userId) {
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getUserId, userId)
                .orderByDesc(RepairOrder::getCreateTime);
        return repairOrderMapper.selectList(wrapper);
    }

    @Override
    public List<RepairOrder> getPendingOrders() {
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getStatus, "PENDING")
                .orderByDesc(RepairOrder::getCreateTime);
        return repairOrderMapper.selectList(wrapper);
    }

    @Override
    public RepairOrder assignOrder(RepairAssignDTO dto) {
        RepairOrder order = repairOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            return null;
        }
        order.setRepairmanId(dto.getRepairmanId());
        order.setRepairmanName(dto.getRepairmanName());
        order.setStatus("ASSIGNED");
        repairOrderMapper.updateById(order);
        return order;
    }

    @Override
    public RepairOrder completeOrder(Long orderId, String feedback) {
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        order.setStatus("COMPLETED");
        order.setFeedback(feedback);
        repairOrderMapper.updateById(order);
        return order;
    }

    @Override
    public List<RepairOrder> getRepairmanOrders(Long repairmanId) {
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RepairOrder::getRepairmanId, repairmanId)
                .orderByDesc(RepairOrder::getCreateTime);
        return repairOrderMapper.selectList(wrapper);
    }

    @Override
    public List<RepairOrder> getAllOrders() {
        LambdaQueryWrapper<RepairOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(RepairOrder::getCreateTime);
        return repairOrderMapper.selectList(wrapper);
    }

    @Override
    public RepairOrder acceptOrder(Long orderId, Long repairmanId, String repairmanName) {
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        order.setRepairmanId(repairmanId);
        order.setRepairmanName(repairmanName);
        order.setStatus("PROCESSING");
        repairOrderMapper.updateById(order);
        return order;
    }
}