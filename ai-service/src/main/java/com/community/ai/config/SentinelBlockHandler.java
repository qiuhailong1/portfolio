package com.community.ai.config;

import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.community.common.result.Result;

public class SentinelBlockHandler {
    public static Result<?> handleBlock(BlockException ex) {
        return Result.fail(429, "AI服务繁忙，请稍后重试");
    }
}
