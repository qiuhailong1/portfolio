package com.community.repair.service;

import com.community.common.dto.RepairAssignDTO;
import com.community.common.dto.RepairSubmitDTO;
import com.community.common.entity.RepairOrder;

import java.util.List;

public interface RepairService {

    RepairOrder submit(RepairSubmitDTO dto);

    RepairOrder getOrderById(Long orderId);

    List<RepairOrder> getUserOrders(Long userId);

    List<RepairOrder> getPendingOrders();

    RepairOrder assignOrder(RepairAssignDTO dto);

    RepairOrder completeOrder(Long orderId, String feedback);

    List<RepairOrder> getRepairmanOrders(Long repairmanId);

    List<RepairOrder> getAllOrders();

    RepairOrder acceptOrder(Long orderId, Long repairmanId, String repairmanName);
}