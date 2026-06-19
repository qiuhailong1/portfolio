package com.community.announcement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.announcement.mapper.AnnouncementMapper;
import com.community.announcement.mapper.AnnouncementReadMapper;
import com.community.announcement.service.AnnouncementService;
import com.community.common.dto.AnnouncementDTO;
import com.community.common.entity.Announcement;
import com.community.common.entity.AnnouncementRead;
import com.community.common.event.AnnouncementCreatedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;
    @Autowired
    private AnnouncementReadMapper announcementReadMapper;
    @Autowired
    private StreamBridge streamBridge;

    @Override
    public Announcement publish(AnnouncementDTO dto) {
        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setPublisherId(dto.getPublisherId());
        announcement.setPublisherName(dto.getPublisherName());
        announcement.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);

        AnnouncementCreatedEvent event = new AnnouncementCreatedEvent();
        event.setAnnouncementId(announcement.getId());
        event.setTitle(announcement.getTitle());
        event.setContent(announcement.getContent());
        streamBridge.send("announcementCreated-out-0", event);

        return announcement;
    }

    @Override
    public List<Announcement> list() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectList(wrapper);
    }

    @Override
    public Announcement getById(Long id) {
        return announcementMapper.selectById(id);
    }

    @Override
    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }

    @Override
    public void markAsRead(Long announcementId, Long userId) {
        LambdaQueryWrapper<AnnouncementRead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementRead::getAnnouncementId, announcementId)
               .eq(AnnouncementRead::getUserId, userId);
        if (announcementReadMapper.selectCount(wrapper) == 0) {
            AnnouncementRead read = new AnnouncementRead();
            read.setAnnouncementId(announcementId);
            read.setUserId(userId);
            read.setReadTime(LocalDateTime.now());
            announcementReadMapper.insert(read);
        }
    }

    @Override
    public List<Announcement> getUnread(Long userId) {
        LambdaQueryWrapper<AnnouncementRead> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(AnnouncementRead::getUserId, userId);
        List<AnnouncementRead> readList = announcementReadMapper.selectList(readWrapper);
        List<Long> readAnnouncementIds = readList.stream()
                .map(AnnouncementRead::getAnnouncementId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (!readAnnouncementIds.isEmpty()) {
            wrapper.notIn(Announcement::getId, readAnnouncementIds);
        }
        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectList(wrapper);
    }
}