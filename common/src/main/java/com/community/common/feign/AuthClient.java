package com.community.common.feign;

import com.community.common.entity.User;
import com.community.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-service", path = "/api/auth")
public interface AuthClient {

    @GetMapping("/user/{userId}")
    Result<User> getUserById(@PathVariable("userId") Long userId);
}