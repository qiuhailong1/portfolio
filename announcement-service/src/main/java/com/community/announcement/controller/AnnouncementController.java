package com.community.announcement.controller;

import com.community.announcement.service.AnnouncementService;
import com.community.common.dto.AnnouncementDTO;
import com.community.common.entity.Announcement;
import com.community.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping("/publish")
    public Result<Announcement> publish(@Valid @RequestBody AnnouncementDTO dto) {
        Announcement announcement = announcementService.publish(dto);
        return Result.success(announcement);
    }

    @GetMapping("/list")
    public Result<List<Announcement>> list() {
        List<Announcement> list = announcementService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        return Result.success(announcement);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success();
    }

    @PostMapping("/read/{announcementId}")
    public Result<Void> markAsRead(@PathVariable Long announcementId,
                                   @RequestHeader("X-UserId") Long userId) {
        announcementService.markAsRead(announcementId, userId);
        return Result.success();
    }

    @GetMapping("/unread/{userId}")
    public Result<List<Announcement>> getUnread(@PathVariable Long userId) {
        List<Announcement> list = announcementService.getUnread(userId);
        return Result.success(list);
    }
}