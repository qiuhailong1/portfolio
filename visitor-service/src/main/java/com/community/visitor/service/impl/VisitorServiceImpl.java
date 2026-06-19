package com.community.visitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.dto.VisitorApplyDTO;
import com.community.common.entity.Visitor;
import com.community.common.event.VisitorCreatedEvent;
import com.community.common.feign.ResidentClient;
import com.community.common.result.Result;
import com.community.common.util.AccessCodeUtil;
import com.community.visitor.mapper.VisitorMapper;
import com.community.visitor.service.VisitorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VisitorServiceImpl implements VisitorService {

    private static final Logger log = LoggerFactory.getLogger(VisitorServiceImpl.class);

    private final VisitorMapper visitorMapper;
    private final ResidentClient residentClient;
    private final StreamBridge streamBridge;

    @Autowired
    public VisitorServiceImpl(VisitorMapper visitorMapper, ResidentClient residentClient, StreamBridge streamBridge) {
        this.visitorMapper = visitorMapper;
        this.residentClient = residentClient;
        this.streamBridge = streamBridge;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Visitor apply(VisitorApplyDTO dto) {
        // 1. 校验房屋绑定关系
        Result<Boolean> validateResult = residentClient.validateHouse(
                dto.getResidentUserId(), dto.getHouseId());
        if (validateResult.getData() == null || !validateResult.getData()) {
            throw new RuntimeException("房屋校验失败：该住户未绑定此房屋");
        }

        // 2. 生成通行码
        String accessCode = AccessCodeUtil.generate();

        // 3. 创建访客记录
        Visitor visitor = new Visitor();
        visitor.setResidentUserId(dto.getResidentUserId());
        visitor.setHouseId(dto.getHouseId());
        visitor.setVisitorName(dto.getVisitorName());
        visitor.setVisitorPhone(dto.getVisitorPhone());
        visitor.setIdCard(dto.getIdCard());
        visitor.setPlateNumber(dto.getPlateNumber());
        visitor.setVisitTime(dto.getVisitTime());
        visitor.setLeaveTime(dto.getLeaveTime());
        visitor.setReason(dto.getReason());
        visitor.setAccessCode(accessCode);
        visitor.setStatus("PENDING");

        visitorMapper.insert(visitor);

        // 4. 发送访客创建事件通知（非关键流程，失败不影响预约）
        try {
            VisitorCreatedEvent event = new VisitorCreatedEvent(
                    visitor.getId(),
                    visitor.getResidentUserId(),
                    visitor.getVisitorName(),
                    visitor.getAccessCode(),
                    visitor.getVisitTime()
            );
            streamBridge.send("visitorCreated-out-0",
                    MessageBuilder.withPayload(event).build());
        } catch (Exception e) {
            log.warn("发送访客创建事件失败（预约已成功）: visitorId={}", visitor.getId(), e);
        }

        log.info("访客申请成功: visitorId={}, accessCode={}", visitor.getId(), accessCode);
        return visitor;
    }

    @Override
    public Visitor getById(Long visitorId) {
        return visitorMapper.selectById(visitorId);
    }

    @Override
    public List<Visitor> getByResidentUserId(Long userId) {
        LambdaQueryWrapper<Visitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Visitor::getResidentUserId, userId)
                .orderByDesc(Visitor::getCreateTime);
        return visitorMapper.selectList(wrapper);
    }

    @Override
    public List<Visitor> getPendingVisitors() {
        LambdaQueryWrapper<Visitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Visitor::getStatus, "PENDING")
                .orderByDesc(Visitor::getCreateTime);
        return visitorMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long visitorId) {
        Visitor visitor = new Visitor();
        visitor.setId(visitorId);
        visitor.setStatus("APPROVED");
        visitorMapper.updateById(visitor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long visitorId) {
        Visitor visitor = new Visitor();
        visitor.setId(visitorId);
        visitor.setStatus("REJECTED");
        visitorMapper.updateById(visitor);
    }

    @Override
    public Visitor getByAccessCode(String accessCode) {
        LambdaQueryWrapper<Visitor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Visitor::getAccessCode, accessCode);
        return visitorMapper.selectOne(wrapper);
    }
}