package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.RoutingDtos;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.RoutingRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routing-rules")
@RequiredArgsConstructor
public class RoutingRuleController {
    private final RoutingRuleService routingRuleService;

    @GetMapping
    public ApiResponse<List<RoutingDtos.RoutingRuleDto>> list() {
        return ApiResponse.ok(routingRuleService.list(SecurityUtils.currentUser()));
    }

    @PostMapping
    public ApiResponse<RoutingDtos.RoutingRuleDto> create(@Valid @RequestBody RoutingDtos.RoutingRuleRequest request) {
        return ApiResponse.created(routingRuleService.create(SecurityUtils.currentUser(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<RoutingDtos.RoutingRuleDto> update(@PathVariable UUID id, @Valid @RequestBody RoutingDtos.RoutingRuleRequest request) {
        return ApiResponse.ok(routingRuleService.update(SecurityUtils.currentUser(), id, request));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<RoutingDtos.RoutingRuleDto> toggle(@PathVariable UUID id) {
        return ApiResponse.ok(routingRuleService.toggle(SecurityUtils.currentUser(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        routingRuleService.delete(SecurityUtils.currentUser(), id);
        return ApiResponse.ok(null);
    }
}
