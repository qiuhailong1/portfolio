package com.community.repair.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.community.common.dto.RepairAssignDTO;
import com.community.common.dto.RepairSubmitDTO;
import com.community.common.entity.RepairOrder;
import com.community.common.result.Result;
import com.community.repair.config.SentinelBlockHandler;
import com.community.repair.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/repair")
public class RepairController {

    private final RepairService repairService;

    @Autowired
    public RepairController(RepairService repairService) {
        this.repairService = repairService;
    }

    @PostMapping("/submit")
    @SentinelResource(value = "submitRepair",
            blockHandlerClass = SentinelBlockHandler.class,
            blockHandler = "handleBlock")
    public Result<RepairOrder> submit(@Valid @RequestBody RepairSubmitDTO dto) {
        RepairOrder order = repairService.submit(dto);
        if (order == null) {
            return Result.fail("房屋验证失败，请确认房屋信息");
        }
        return Result.success(order);
    }

    @GetMapping("/order/{orderId}")
    public Result<RepairOrder> getOrder(@PathVariable Long orderId) {
        RepairOrder order = repairService.getOrderById(orderId);
        if (order == null) {
            return Result.fail("报修订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/user/{userId}")
    public Result<List<RepairOrder>> getUserOrders(@PathVariable Long userId) {
        return Result.success(repairService.getUserOrders(userId));
    }

    @GetMapping("/pending")
    public Result<List<RepairOrder>> getPendingOrders() {
        return Result.success(repairService.getPendingOrders());
    }

    @PutMapping("/assign")
    public Result<RepairOrder> assign(@RequestBody RepairAssignDTO dto) {
        RepairOrder order = repairService.assignOrder(dto);
        if (order == null) {
            return Result.fail("报修订单不存在");
        }
        return Result.success(order);
    }

    @PutMapping("/complete/{orderId}")
    public Result<RepairOrder> complete(@PathVariable Long orderId,
                                         @RequestParam String feedback) {
        RepairOrder order = repairService.completeOrder(orderId, feedback);
        if (order == null) {
            return Result.fail("报修订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/repairman/{repairmanId}")
    public Result<List<RepairOrder>> getRepairmanOrders(@PathVariable Long repairmanId) {
        return Result.success(repairService.getRepairmanOrders(repairmanId));
    }

    @GetMapping("/all")
    public Result<List<RepairOrder>> getAllOrders() {
        return Result.success(repairService.getAllOrders());
    }

    @PostMapping("/accept/{orderId}")
    public Result<RepairOrder> acceptOrder(@PathVariable Long orderId,
                                           @RequestHeader("X-UserId") Long userId,
                                           @RequestHeader("X-Username") String username) {
        RepairOrder order = repairService.acceptOrder(orderId, userId, username);
        if (order == null) {
            return Result.fail("报修订单不存在");
        }
        return Result.success(order);
    }

    @PostMapping("/complete/{orderId}")
    public Result<RepairOrder> completeOrder(@PathVariable Long orderId,
                                             @RequestParam(defaultValue = "已完成") String feedback) {
        RepairOrder order = repairService.completeOrder(orderId, feedback);
        if (order == null) {
            return Result.fail("报修订单不存在");
        }
        return Result.success(order);
    }
}