package com.replyroute.api.mapper;

import com.replyroute.api.dto.AuthDtos;
import com.replyroute.api.dto.DepartmentDtos;
import com.replyroute.api.dto.FormDtos;
import com.replyroute.api.dto.InquiryDtos;
import com.replyroute.api.dto.IntegrationDtos;
import com.replyroute.api.dto.RoutingDtos;
import com.replyroute.api.dto.TeamDtos;
import com.replyroute.api.entity.AppUser;
import com.replyroute.api.entity.Company;
import com.replyroute.api.entity.Department;
import com.replyroute.api.entity.Inquiry;
import com.replyroute.api.entity.InquiryForm;
import com.replyroute.api.entity.InquiryNote;
import com.replyroute.api.entity.InquiryTimeline;
import com.replyroute.api.entity.IntegrationAccount;
import com.replyroute.api.entity.RoutingRule;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.repository.CompanyRepository;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.util.StringListCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ApiMapper {
    private final CompanyRepository companyRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;

    public AuthDtos.UserDto toUserDto(AppUser user) {
        var companyName = companyRepository.findById(user.getCompanyId()).map(Company::getName).orElse("");
        var departmentName = user.getDepartmentId() == null
                ? "All"
                : departmentRepository.findById(user.getDepartmentId()).map(Department::getName).orElse("");
        return new AuthDtos.UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                departmentName,
                user.getDepartmentId(),
                companyName,
                user.getCompanyId()
        );
    }

    public DepartmentDtos.DepartmentDto toDepartmentDto(Department department) {
        return new DepartmentDtos.DepartmentDto(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.isActive(),
                department.getSlaMinutes(),
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }

    public TeamDtos.UserSummaryDto toUserSummaryDto(AppUser user) {
        var departmentName = user.getDepartmentId() == null
                ? "All"
                : departmentRepository.findById(user.getDepartmentId()).map(Department::getName).orElse("");
        return new TeamDtos.UserSummaryDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                departmentName,
                user.getDepartmentId(),
                user.isActive()
        );
    }

    public RoutingDtos.RoutingRuleDto toRoutingRuleDto(RoutingRule rule) {
        var departmentName = departmentRepository.findById(rule.getTargetDepartmentId()).map(Department::getName).orElse("");
        return new RoutingDtos.RoutingRuleDto(
                rule.getId(),
                rule.getName(),
                rule.getDescription(),
                StringListCodec.decode(rule.getKeywords()),
                rule.getTargetDepartmentId(),
                departmentName,
                rule.getPriority(),
                rule.isActive(),
                rule.getSortOrder(),
                rule.getRoutingReason(),
                rule.getNextAction(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }

    public InquiryDtos.InquiryDto toInquiryDto(Inquiry inquiry, List<InquiryNote> notes, List<InquiryTimeline> timeline) {
        var departments = departmentNames(List.of(inquiry.getRoutedDepartmentId(), inquiry.getAssignedDepartmentId()));
        var users = userNames(nullableIdList(inquiry.getAssignedOwnerId()));
        var matchedRuleName = inquiry.getMatchedRuleId() == null
                ? null
                : "Matched Rule";
        return new InquiryDtos.InquiryDto(
                inquiry.getId(),
                inquiry.getCustomerName(),
                inquiry.getCustomerEmail(),
                inquiry.getCustomerPhone(),
                inquiry.getCustomerCompanyName(),
                inquiry.getMessage(),
                inquiry.getChannel(),
                inquiry.getCategory(),
                inquiry.getPriority(),
                inquiry.getRoutedDepartmentId(),
                departments.getOrDefault(inquiry.getRoutedDepartmentId(), ""),
                inquiry.getAssignedDepartmentId(),
                departments.getOrDefault(inquiry.getAssignedDepartmentId(), ""),
                inquiry.getAssignedOwnerId(),
                users.get(inquiry.getAssignedOwnerId()),
                inquiry.getStatus(),
                inquiry.getSourcePage(),
                inquiry.getLeadSource(),
                inquiry.getMatchedRuleId(),
                matchedRuleName,
                StringListCodec.decode(inquiry.getMatchedKeywords()),
                inquiry.getConfidence(),
                inquiry.getRoutingReason(),
                inquiry.getNextAction(),
                inquiry.isRoutingOverridden(),
                inquiry.getSlaDeadline(),
                inquiry.getFirstResponseAt(),
                inquiry.getLastResponseAt(),
                inquiry.getResolvedAt(),
                inquiry.getExternalConversationId(),
                inquiry.getExternalMessageId(),
                inquiry.getExternalSenderId(),
                inquiry.getCreatedAt(),
                inquiry.getUpdatedAt(),
                notes.stream().map(this::toNoteDto).toList(),
                timeline.stream().map(this::toTimelineDto).toList()
        );
    }

    public InquiryDtos.InquiryNoteDto toNoteDto(InquiryNote note) {
        return new InquiryDtos.InquiryNoteDto(
                note.getId(),
                note.getAuthorUserId(),
                appUserRepository.findById(note.getAuthorUserId()).map(AppUser::getFullName).orElse("Unknown"),
                note.getNote(),
                note.isInternal(),
                note.getCreatedAt()
        );
    }

    public InquiryDtos.InquiryTimelineDto toTimelineDto(InquiryTimeline item) {
        var actorName = item.getActorUserId() == null
                ? null
                : appUserRepository.findById(item.getActorUserId()).map(AppUser::getFullName).orElse("Unknown");
        return new InquiryDtos.InquiryTimelineDto(
                item.getId(),
                item.getActorUserId(),
                actorName,
                item.getEventType().name(),
                item.getDescription(),
                item.getCreatedAt()
        );
    }

    public FormDtos.InquiryFormDto toFormDto(InquiryForm form) {
        var departmentName = departmentRepository.findById(form.getDepartmentId()).map(Department::getName).orElse("");
        var createdBy = appUserRepository.findById(form.getCreatedByUserId()).map(AppUser::getFullName).orElse("Unknown");
        return new FormDtos.InquiryFormDto(
                form.getId(),
                form.getTitle(),
                form.getSlug(),
                form.getDescription(),
                form.getDepartmentId(),
                departmentName,
                form.getInquiryType(),
                form.getStatus(),
                form.getFields(),
                form.getCreatedByUserId(),
                createdBy,
                form.getCreatedAt(),
                form.getUpdatedAt()
        );
    }

    public FormDtos.PublicFormDto toPublicFormDto(InquiryForm form) {
        return new FormDtos.PublicFormDto(
                form.getTitle(),
                form.getSlug(),
                form.getDescription(),
                form.getInquiryType(),
                form.getFields()
        );
    }

    public IntegrationDtos.IntegrationDto toIntegrationDto(IntegrationAccount integration) {
        return new IntegrationDtos.IntegrationDto(
                integration.getId(),
                integration.getProvider(),
                integration.getDisplayName(),
                integration.getExternalAccountId(),
                integration.getStatus(),
                integration.getMetadata(),
                integration.getTokenExpiresAt(),
                integration.getCreatedAt(),
                integration.getUpdatedAt()
        );
    }

    private Map<UUID, String> departmentNames(List<UUID> ids) {
        return ids.stream()
                .filter(id -> id != null)
                .distinct()
                .map(id -> Map.entry(id, departmentRepository.findById(id).map(Department::getName).orElse("")))
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Map<UUID, String> userNames(List<UUID> ids) {
        return ids.stream()
                .filter(id -> id != null)
                .distinct()
                .map(id -> Map.entry(id, appUserRepository.findById(id).map(AppUser::getFullName).orElse("")))
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private List<UUID> nullableIdList(UUID id) {
        return id == null ? List.of() : List.of(id);
    }
}
