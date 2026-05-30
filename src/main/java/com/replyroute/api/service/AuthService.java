package com.replyroute.api.service;

import com.replyroute.api.dto.AuthDtos;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ApiMapper apiMapper;

    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request) {
        var user = appUserRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new ForbiddenException("User is inactive");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return new AuthDtos.LoginResponse(jwtService.generate(user), apiMapper.toUserDto(user));
    }
}
