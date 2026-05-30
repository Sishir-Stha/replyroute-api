package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.DepartmentDtos;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.DepartmentService;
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
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;

    @GetMapping
    public ApiResponse<List<DepartmentDtos.DepartmentDto>> list() {
        return ApiResponse.ok(departmentService.list(SecurityUtils.currentUser()));
    }

    @PostMapping
    public ApiResponse<DepartmentDtos.DepartmentDto> create(@Valid @RequestBody DepartmentDtos.DepartmentRequest request) {
        return ApiResponse.created(departmentService.create(SecurityUtils.currentUser(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<DepartmentDtos.DepartmentDto> update(@PathVariable UUID id, @Valid @RequestBody DepartmentDtos.DepartmentRequest request) {
        return ApiResponse.ok(departmentService.update(SecurityUtils.currentUser(), id, request));
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<DepartmentDtos.DepartmentDto> toggle(@PathVariable UUID id) {
        return ApiResponse.ok(departmentService.toggle(SecurityUtils.currentUser(), id));
    }
}
