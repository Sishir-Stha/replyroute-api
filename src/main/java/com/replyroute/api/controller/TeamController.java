package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.TeamDtos;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;

    @GetMapping
    public ApiResponse<List<TeamDtos.UserSummaryDto>> list() {
        return ApiResponse.ok(teamService.list(SecurityUtils.currentUser()));
    }

    @PostMapping
    public ApiResponse<TeamDtos.UserSummaryDto> create(@Valid @RequestBody TeamDtos.UserRequest request) {
        return ApiResponse.created(teamService.create(SecurityUtils.currentUser(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<TeamDtos.UserSummaryDto> update(@PathVariable UUID id, @Valid @RequestBody TeamDtos.UserRequest request) {
        return ApiResponse.ok(teamService.update(SecurityUtils.currentUser(), id, request));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<TeamDtos.UserSummaryDto> toggle(@PathVariable UUID id) {
        return ApiResponse.ok(teamService.toggle(SecurityUtils.currentUser(), id));
    }
}
