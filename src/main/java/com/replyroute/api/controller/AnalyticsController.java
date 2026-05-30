package com.replyroute.api.controller;

import com.replyroute.api.dto.AnalyticsDtos;
import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ApiResponse<AnalyticsDtos.DashboardSummaryDto> dashboard() {
        return ApiResponse.ok(analyticsService.dashboard(SecurityUtils.currentUser()));
    }

    @GetMapping("/inquiries-by-channel")
    public ApiResponse<List<AnalyticsDtos.ChartPointDto>> inquiriesByChannel() {
        return ApiResponse.ok(analyticsService.inquiriesByChannel(SecurityUtils.currentUser()));
    }

    @GetMapping("/inquiries-by-department")
    public ApiResponse<List<AnalyticsDtos.ChartPointDto>> inquiriesByDepartment() {
        return ApiResponse.ok(analyticsService.inquiriesByDepartment(SecurityUtils.currentUser()));
    }

    @GetMapping("/weekly-volume")
    public ApiResponse<List<AnalyticsDtos.ChartPointDto>> weeklyVolume() {
        return ApiResponse.ok(List.of());
    }

    @GetMapping("/response-status")
    public ApiResponse<List<AnalyticsDtos.ChartPointDto>> responseStatus() {
        return ApiResponse.ok(analyticsService.responseStatus(SecurityUtils.currentUser()));
    }

    @GetMapping("/team-performance")
    public ApiResponse<List<AnalyticsDtos.TeamPerformanceDto>> teamPerformance() {
        return ApiResponse.ok(analyticsService.teamPerformance(SecurityUtils.currentUser()));
    }
}
