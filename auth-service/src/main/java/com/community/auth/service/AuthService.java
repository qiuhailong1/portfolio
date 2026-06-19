package com.community.auth.service;

import com.community.common.dto.LoginDTO;
import com.community.common.dto.LoginVO;
import com.community.common.entity.User;

public interface AuthService {
    LoginVO login(LoginDTO loginDTO);
    User getUserById(Long userId);
    void register(User user);
}