package com.community.auth.controller;

import com.community.auth.service.AuthService;
import com.community.common.dto.LoginDTO;
import com.community.common.dto.LoginVO;
import com.community.common.entity.User;
import com.community.common.result.Result;
import com.community.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO);
    }

    @GetMapping("/init-test-users")
    public Result<String> initTestUsers() {
        return Result.success("Test users initialization endpoint");
    }

    @GetMapping("/user/{userId}")
    public Result<User> getUserById(@PathVariable Long userId) {
        User user = authService.getUserById(userId);
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        authService.register(user);
        return Result.success();
    }

    @GetMapping("/verify")
    public Result<Boolean> verify(@RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        boolean valid = !JwtUtil.isExpired(token) && JwtUtil.validate(token);
        return Result.success(valid);
    }
}