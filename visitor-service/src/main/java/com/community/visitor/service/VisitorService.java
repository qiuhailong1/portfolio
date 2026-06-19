package com.community.visitor.service;

import com.community.common.dto.VisitorApplyDTO;
import com.community.common.entity.Visitor;

import java.util.List;

public interface VisitorService {
    Visitor apply(VisitorApplyDTO dto);

    Visitor getById(Long visitorId);

    List<Visitor> getByResidentUserId(Long userId);

    List<Visitor> getPendingVisitors();

    void approve(Long visitorId);

    void reject(Long visitorId);

    Visitor getByAccessCode(String accessCode);
}