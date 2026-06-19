package com.community.ai.feign;

import com.community.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(name = "announcement-service")
public interface AnnouncementFeignClient {
    @GetMapping("/api/announcement/list")
    Result<List<Map<String, Object>>> getAnnouncementList();
}
