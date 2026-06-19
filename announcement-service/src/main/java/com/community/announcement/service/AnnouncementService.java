package com.community.announcement.service;

import com.community.common.dto.AnnouncementDTO;
import com.community.common.entity.Announcement;
import com.community.common.entity.AnnouncementRead;

import java.util.List;

public interface AnnouncementService {
    Announcement publish(AnnouncementDTO dto);

    List<Announcement> list();

    Announcement getById(Long id);

    void delete(Long id);

    void markAsRead(Long announcementId, Long userId);

    List<Announcement> getUnread(Long userId);
}