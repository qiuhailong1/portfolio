package com.community.notification.consumer;

import com.community.common.event.AnnouncementCreatedEvent;
import com.community.common.event.RepairCreatedEvent;
import com.community.common.event.VisitorCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class NotificationConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @Bean
    public Consumer<RepairCreatedEvent> repairCreated() {
        return event -> log.info("【维修通知】新的报修单已生成: 工单ID={}, 标题={}, 请维修员注意接单",
                event.getOrderId(), event.getTitle());
    }

    @Bean
    public Consumer<VisitorCreatedEvent> visitorCreated() {
        return event -> log.info("【访客通知】住户您好，访客{}已预约，通行码: {}，到访时间: {}",
                event.getVisitorName(), event.getAccessCode(), event.getVisitTime());
    }

    @Bean
    public Consumer<AnnouncementCreatedEvent> announcementCreated() {
        return event -> log.info("【公告通知】新公告已发布: {}, 内容: {}",
                event.getTitle(), event.getContent());
    }
}