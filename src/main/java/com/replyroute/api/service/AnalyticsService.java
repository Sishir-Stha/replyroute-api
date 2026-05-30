package com.replyroute.api.service;

import com.replyroute.api.dto.AnalyticsDtos;
import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.InquiryRepository;
import com.replyroute.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final InquiryRepository inquiryRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;
    private final PermissionService permissionService;

    public AnalyticsDtos.DashboardSummaryDto dashboard(CurrentUser user) {
        var total = user.isSuperAdmin()
                ? inquiryRepository.countByCompanyId(user.companyId())
                : inquiryRepository.countByCompanyIdAndAssignedDepartmentId(user.companyId(), user.departmentId());
        var pending = countStatus(user, InquiryStatus.PENDING) + countStatus(user, InquiryStatus.NEW) + countStatus(user, InquiryStatus.ASSIGNED);
        var resolved = countStatus(user, InquiryStatus.RESOLVED);
        var high = user.isSuperAdmin()
                ? inquiryRepository.countByCompanyIdAndPriority(user.companyId(), com.replyroute.api.enums.Priority.HIGH)
                        + inquiryRepository.countByCompanyIdAndPriority(user.companyId(), com.replyroute.api.enums.Priority.URGENT)
                : inquiryRepository.findByCompanyIdAndAssignedDepartmentIdOrderByCreatedAtDesc(user.companyId(), user.departmentId()).stream()
                        .filter(inquiry -> inquiry.getPriority() == com.replyroute.api.enums.Priority.HIGH || inquiry.getPriority() == com.replyroute.api.enums.Priority.URGENT)
                        .count();
        return new AnalyticsDtos.DashboardSummaryDto(total, pending, resolved, high, user.isSuperAdmin() ? "All Departments" : "Own Department");
    }

    public List<AnalyticsDtos.ChartPointDto> inquiriesByChannel(CurrentUser user) {
        permissionService.requireFullAnalytics(user);
        return Arrays.stream(Channel.values())
                .map(channel -> new AnalyticsDtos.ChartPointDto(channel.name(), user.isSuperAdmin()
                        ? inquiryRepository.countByCompanyIdAndChannel(user.companyId(), channel)
                        : inquiryRepository.countByCompanyIdAndAssignedDepartmentIdAndChannel(user.companyId(), user.departmentId(), channel)))
                .filter(point -> point.value() > 0)
                .toList();
    }

    public List<AnalyticsDtos.ChartPointDto> inquiriesByDepartment(CurrentUser user) {
        permissionService.requireFullAnalytics(user);
        return departmentRepository.findByCompanyIdOrderByName(user.companyId()).stream()
                .filter(department -> user.isSuperAdmin() || department.getId().equals(user.departmentId()))
                .map(department -> new AnalyticsDtos.ChartPointDto(
                        department.getName(),
                        inquiryRepository.countByCompanyIdAndAssignedDepartmentId(user.companyId(), department.getId())
                ))
                .toList();
    }

    public List<AnalyticsDtos.ChartPointDto> responseStatus(CurrentUser user) {
        permissionService.requireFullAnalytics(user);
        return Arrays.stream(InquiryStatus.values())
                .map(status -> new AnalyticsDtos.ChartPointDto(status.name(), countStatus(user, status)))
                .filter(point -> point.value() > 0)
                .toList();
    }

    public List<AnalyticsDtos.TeamPerformanceDto> teamPerformance(CurrentUser user) {
        permissionService.requireFullAnalytics(user);
        var users = user.isSuperAdmin()
                ? appUserRepository.findByCompanyIdOrderByFullName(user.companyId())
                : appUserRepository.findByCompanyIdAndDepartmentIdOrderByFullName(user.companyId(), user.departmentId());
        return users.stream()
                .map(member -> new AnalyticsDtos.TeamPerformanceDto(
                        member.getFullName(),
                        member.getDepartmentId() == null ? "All" : departmentRepository.findById(member.getDepartmentId()).map(com.replyroute.api.entity.Department::getName).orElse(""),
                        member.getRole().name(),
                        0,
                        0,
                        "Mock"
                ))
                .toList();
    }

    private long countStatus(CurrentUser user, InquiryStatus status) {
        return user.isSuperAdmin()
                ? inquiryRepository.countByCompanyIdAndStatus(user.companyId(), status)
                : inquiryRepository.countByCompanyIdAndAssignedDepartmentIdAndStatus(user.companyId(), user.departmentId(), status);
    }
}
