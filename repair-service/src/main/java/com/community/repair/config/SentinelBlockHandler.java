package com.community.repair.config;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.community.common.dto.RepairSubmitDTO;
import com.community.common.result.Result;

public class SentinelBlockHandler {

    public static Result<?> handleBlock(RepairSubmitDTO dto, BlockException ex) {
        return Result.fail(429, "请求过于频繁，请稍后再试");
    }
}