package com.community.visitor.controller;

import com.community.common.dto.VisitorApplyDTO;
import com.community.common.entity.Visitor;
import com.community.common.result.Result;
import com.community.visitor.service.VisitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/visitor")
public class VisitorController {

    private final VisitorService visitorService;

    @Autowired
    public VisitorController(VisitorService visitorService) {
        this.visitorService = visitorService;
    }

    @PostMapping("/apply")
    public Result<Visitor> apply(@Valid @RequestBody VisitorApplyDTO dto) {
        Visitor visitor = visitorService.apply(dto);
        return Result.success(visitor);
    }

    @GetMapping("/{visitorId}")
    public Result<Visitor> getVisitor(@PathVariable Long visitorId) {
        Visitor visitor = visitorService.getById(visitorId);
        return Result.success(visitor);
    }

    @GetMapping("/resident/{userId}")
    public Result<List<Visitor>> getResidentVisitors(@PathVariable Long userId) {
        List<Visitor> visitors = visitorService.getByResidentUserId(userId);
        return Result.success(visitors);
    }

    @GetMapping("/pending")
    public Result<List<Visitor>> getPending() {
        List<Visitor> visitors = visitorService.getPendingVisitors();
        return Result.success(visitors);
    }

    @PutMapping("/approve/{visitorId}")
    public Result<Void> approve(@PathVariable Long visitorId) {
        visitorService.approve(visitorId);
        return Result.success();
    }

    @PutMapping("/reject/{visitorId}")
    public Result<Void> reject(@PathVariable Long visitorId) {
        visitorService.reject(visitorId);
        return Result.success();
    }

    @GetMapping("/code/{accessCode}")
    public Result<Visitor> validateCode(@PathVariable String accessCode) {
        Visitor visitor = visitorService.getByAccessCode(accessCode);
        if (visitor == null) {
            return Result.fail(404, "通行码无效或不存在");
        }
        return Result.success(visitor);
    }
}