package com.replyroute.api.dto;

import java.util.List;

public final class AnalyticsDtos {
    private AnalyticsDtos() {
    }

    public record DashboardSummaryDto(
            long totalInquiries,
            long pendingMessages,
            long resolved,
            long highPriority,
            String scope
    ) {
    }

    public record ChartPointDto(String name, long value) {
    }

    public record TeamPerformanceDto(
            String name,
            String department,
            String role,
            long active,
            long resolvedToday,
            String avgResponse
    ) {
    }

    public record AnalyticsBundleDto(
            DashboardSummaryDto dashboard,
            List<ChartPointDto> inquiriesByChannel,
            List<ChartPointDto> inquiriesByDepartment,
            List<ChartPointDto> responseStatus,
            List<TeamPerformanceDto> teamPerformance
    ) {
    }
}
