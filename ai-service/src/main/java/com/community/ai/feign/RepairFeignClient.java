package com.community.ai.feign;

import com.community.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;

@FeignClient(name = "repair-service")
public interface RepairFeignClient {
    @GetMapping("/api/repair/list")
    Result<?> getRepairList(@RequestParam Long userId);

    @GetMapping("/api/repair/stats")
    Result<Map<String, Object>> getRepairStats();
}
