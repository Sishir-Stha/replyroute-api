package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.IntegrationDtos;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations")
@RequiredArgsConstructor
public class IntegrationController {
    private final IntegrationService integrationService;

    @GetMapping
    public ApiResponse<List<IntegrationDtos.IntegrationDto>> list() {
        return ApiResponse.ok(integrationService.list(SecurityUtils.currentUser()));
    }

    @PostMapping("/{provider}/connect-placeholder")
    public ApiResponse<IntegrationDtos.IntegrationDto> connectPlaceholder(@PathVariable IntegrationProvider provider) {
        return ApiResponse.ok(integrationService.connectPlaceholder(SecurityUtils.currentUser(), provider));
    }

    @PatchMapping("/{id}/disconnect")
    public ApiResponse<IntegrationDtos.IntegrationDto> disconnect(@PathVariable UUID id) {
        return ApiResponse.ok(integrationService.disconnect(SecurityUtils.currentUser(), id));
    }
}
