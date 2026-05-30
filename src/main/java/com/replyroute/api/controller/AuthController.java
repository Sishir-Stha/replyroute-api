package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.AuthDtos;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final AppUserRepository appUserRepository;
    private final ApiMapper apiMapper;

    @PostMapping("/login")
    public ApiResponse<AuthDtos.LoginResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<AuthDtos.UserDto> me() {
        var currentUser = SecurityUtils.currentUser();
        var user = appUserRepository.findById(currentUser.id()).orElseThrow();
        return ApiResponse.ok(apiMapper.toUserDto(user));
    }
}
