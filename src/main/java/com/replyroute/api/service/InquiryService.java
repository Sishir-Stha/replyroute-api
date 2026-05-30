package com.replyroute.api.service;

import com.replyroute.api.dto.InquiryDtos;
import com.replyroute.api.entity.ExternalMessageLog;
import com.replyroute.api.entity.Inquiry;
import com.replyroute.api.entity.InquiryNote;
import com.replyroute.api.entity.InquiryTimeline;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.enums.MessageDirection;
import com.replyroute.api.enums.TimelineEventType;
import com.replyroute.api.exception.BadRequestException;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.ExternalMessageLogRepository;
import com.replyroute.api.repository.InquiryNoteRepository;
import com.replyroute.api.repository.InquiryRepository;
import com.replyroute.api.repository.InquiryTimelineRepository;
import com.replyroute.api.routing.RoutingEngineService;
import com.replyroute.api.security.CurrentUser;
import com.replyroute.api.util.StringListCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InquiryService {
    private final InquiryRepository inquiryRepository;
    private final InquiryNoteRepository noteRepository;
    private final InquiryTimelineRepository timelineRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;
    private final ExternalMessageLogRepository externalMessageLogRepository;
    private final RoutingEngineService routingEngineService;
    private final PermissionService permissionService;
    private final ApiMapper mapper;

    public List<InquiryDtos.InquiryDto> list(CurrentUser user, InquiryStatus status, com.replyroute.api.enums.Priority priority,
                                             com.replyroute.api.enums.Channel channel, UUID departmentId, UUID assignedOwnerId,
                                             String search, Instant fromDate, Instant toDate) {
        if (!user.isSuperAdmin() && departmentId != null && !departmentId.equals(user.departmentId())) {
            throw new ForbiddenException("Department filter is outside your department");
        }

        var base = user.isSuperAdmin()
                ? inquiryRepository.findByCompanyIdOrderByCreatedAtDesc(user.companyId())
                : inquiryRepository.findByCompanyIdAndAssignedDepartmentIdOrderByCreatedAtDesc(user.companyId(), user.departmentId());

        return base.stream()
                .filter(inquiry -> status == null || inquiry.getStatus() == status)
                .filter(inquiry -> priority == null || inquiry.getPriority() == priority)
                .filter(inquiry -> channel == null || inquiry.getChannel() == channel)
                .filter(inquiry -> departmentId == null || inquiry.getAssignedDepartmentId().equals(departmentId))
                .filter(inquiry -> assignedOwnerId == null || assignedOwnerId.equals(inquiry.getAssignedOwnerId()))
                .filter(inquiry -> fromDate == null || !inquiry.getCreatedAt().isBefore(fromDate))
                .filter(inquiry -> toDate == null || !inquiry.getCreatedAt().isAfter(toDate))
                .filter(inquiry -> matchesSearch(inquiry, search))
                .sorted(Comparator.comparing(Inquiry::getCreatedAt).reversed())
                .map(this::toDto)
                .toList();
    }

    public InquiryDtos.InquiryDto get(CurrentUser user, UUID inquiryId) {
        var inquiry = getOwnedInquiry(user, inquiryId);
        return toDto(inquiry);
    }

    @Transactional
    public InquiryDtos.InquiryDto create(CurrentUser user, InquiryDtos.CreateInquiryRequest request) {
        var inquiry = createRoutedInquiry(
                user.companyId(),
                request.customerName(),
                request.customerEmail(),
                request.customerPhone(),
                request.customerCompanyName(),
                request.message(),
                request.channel(),
                request.category(),
                request.sourcePage(),
                request.leadSource(),
                null,
                null,
                null,
                null
        );
        return toDto(inquiry);
    }

    @Transactional
    public Inquiry createRoutedInquiry(UUID companyId, String customerName, String customerEmail, String customerPhone,
                                       String customerCompanyName, String message, com.replyroute.api.enums.Channel channel,
                                       String category, String sourcePage, String leadSource, String externalConversationId,
                                       String externalMessageId, String externalSenderId, String rawPayload) {
        if (externalMessageId != null && inquiryRepository.existsByCompanyIdAndExternalMessageId(companyId, externalMessageId)) {
            throw new BadRequestException("External message already processed");
        }

        var routing = routingEngineService.route(companyId, message, category, channel.name());
        var department = departmentRepository.findById(routing.routedDepartmentId())
                .orElseThrow(() -> new NotFoundException("Routed department not found"));
        var now = Instant.now();

        var inquiry = new Inquiry();
        inquiry.setCompanyId(companyId);
        inquiry.setCustomerName(customerName == null || customerName.isBlank() ? "Unknown Customer" : customerName);
        inquiry.setCustomerEmail(customerEmail);
        inquiry.setCustomerPhone(customerPhone);
        inquiry.setCustomerCompanyName(customerCompanyName);
        inquiry.setMessage(message);
        inquiry.setChannel(channel);
        inquiry.setCategory(category);
        inquiry.setPriority(routing.priority());
        inquiry.setRoutedDepartmentId(routing.routedDepartmentId());
        inquiry.setAssignedDepartmentId(routing.routedDepartmentId());
        inquiry.setStatus(InquiryStatus.NEW);
        inquiry.setSourcePage(sourcePage);
        inquiry.setLeadSource(leadSource);
        inquiry.setMatchedRuleId(routing.matchedRuleId());
        inquiry.setMatchedKeywords(StringListCodec.encode(routing.matchedKeywords()));
        inquiry.setConfidence(routing.confidence());
        inquiry.setRoutingReason(routing.routingReason());
        inquiry.setNextAction(routing.nextAction());
        inquiry.setSlaDeadline(now.plusSeconds(Math.max(department.getSlaMinutes(), 1) * 60L));
        inquiry.setExternalConversationId(externalConversationId);
        inquiry.setExternalMessageId(externalMessageId);
        inquiry.setExternalSenderId(externalSenderId);
        inquiry.setRawPayload(rawPayload);
        var saved = inquiryRepository.save(inquiry);

        addTimeline(saved.getId(), null, TimelineEventType.CREATED, "Inquiry received via " + channel);
        addTimeline(saved.getId(), null, TimelineEventType.ROUTING,
                "Automatically routed to " + routing.routedDepartment() + " by " + routing.matchedRule());
        return saved;
    }

    @Transactional
    public InquiryDtos.InquiryDto updateStatus(CurrentUser user, UUID inquiryId, InquiryStatus status) {
        var inquiry = getOwnedInquiry(user, inquiryId);
        inquiry.setStatus(status);
        inquiry.setLastResponseAt(Instant.now());
        if (status == InquiryStatus.RESOLVED) {
            inquiry.setResolvedAt(Instant.now());
        }
        addTimeline(inquiry.getId(), user.id(), TimelineEventType.STATUS_CHANGE, "Status changed to " + status);
        return toDto(inquiryRepository.save(inquiry));
    }

    @Transactional
    public InquiryDtos.InquiryDto addNote(CurrentUser user, UUID inquiryId, InquiryDtos.AddNoteRequest request) {
        var inquiry = getOwnedInquiry(user, inquiryId);
        var note = new InquiryNote();
        note.setInquiryId(inquiry.getId());
        note.setAuthorUserId(user.id());
        note.setNote(request.note());
        note.setInternal(request.internal() == null || request.internal());
        noteRepository.save(note);
        addTimeline(inquiry.getId(), user.id(), TimelineEventType.NOTE, "Note added");
        return toDto(inquiry);
    }

    @Transactional
    public InquiryDtos.InquiryDto assignOwner(CurrentUser user, UUID inquiryId, UUID ownerId) {
        var inquiry = getOwnedInquiry(user, inquiryId);
        permissionService.requireCanAssignOwner(user, inquiry);
        var owner = appUserRepository.findById(ownerId).orElseThrow(() -> new NotFoundException("Owner not found"));
        if (!owner.getCompanyId().equals(user.companyId()) || !owner.getDepartmentId().equals(inquiry.getAssignedDepartmentId())) {
            throw new ForbiddenException("Owner must belong to the assigned department");
        }
        inquiry.setAssignedOwnerId(owner.getId());
        inquiry.setStatus(InquiryStatus.ASSIGNED);
        addTimeline(inquiry.getId(), user.id(), TimelineEventType.ASSIGNMENT, "Assigned owner to " + owner.getFullName());
        return toDto(inquiryRepository.save(inquiry));
    }

    @Transactional
    public InquiryDtos.InquiryDto overrideDepartment(CurrentUser user, UUID inquiryId, UUID departmentId) {
        permissionService.requireSuperAdmin(user);
        var inquiry = getOwnedInquiry(user, inquiryId);
        var department = departmentRepository.findById(departmentId)
                .filter(item -> item.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("Department not found"));
        inquiry.setAssignedDepartmentId(department.getId());
        inquiry.setAssignedOwnerId(null);
        inquiry.setRoutingOverridden(true);
        addTimeline(inquiry.getId(), user.id(), TimelineEventType.OVERRIDE, "Assigned department manually changed to " + department.getName());
        return toDto(inquiryRepository.save(inquiry));
    }

    @Transactional
    public InquiryDtos.InquiryDto reply(CurrentUser user, UUID inquiryId, String message) {
        var inquiry = getOwnedInquiry(user, inquiryId);
        inquiry.setLastResponseAt(Instant.now());
        if (inquiry.getFirstResponseAt() == null) {
            inquiry.setFirstResponseAt(Instant.now());
        }
        addTimeline(inquiry.getId(), user.id(), TimelineEventType.REPLY, "Reply sent: \"" + message + "\"");

        var log = new ExternalMessageLog();
        log.setCompanyId(user.companyId());
        log.setProvider(providerForInquiry(inquiry));
        log.setExternalConversationId(inquiry.getExternalConversationId());
        log.setExternalMessageId("reply-" + UUID.randomUUID());
        log.setDirection(MessageDirection.OUTBOUND);
        log.setPayload("{\"message\":\"" + message.replace("\"", "\\\"") + "\"}");
        log.setProcessed(true);
        externalMessageLogRepository.save(log);
        return toDto(inquiryRepository.save(inquiry));
    }

    private Inquiry getOwnedInquiry(CurrentUser user, UUID inquiryId) {
        var inquiry = inquiryRepository.findByIdAndCompanyId(inquiryId, user.companyId())
                .orElseThrow(() -> new NotFoundException("Inquiry not found"));
        permissionService.requireInquiryAccess(user, inquiry);
        return inquiry;
    }

    private InquiryDtos.InquiryDto toDto(Inquiry inquiry) {
        return mapper.toInquiryDto(
                inquiry,
                noteRepository.findByInquiryIdOrderByCreatedAtAsc(inquiry.getId()),
                timelineRepository.findByInquiryIdOrderByCreatedAtAsc(inquiry.getId())
        );
    }

    private void addTimeline(UUID inquiryId, UUID actorUserId, TimelineEventType type, String description) {
        var timeline = new InquiryTimeline();
        timeline.setInquiryId(inquiryId);
        timeline.setActorUserId(actorUserId);
        timeline.setEventType(type);
        timeline.setDescription(description);
        timelineRepository.save(timeline);
    }

    private boolean matchesSearch(Inquiry inquiry, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        var normalized = search.toLowerCase();
        return value(inquiry.getCustomerName()).contains(normalized)
                || value(inquiry.getCustomerEmail()).contains(normalized)
                || value(inquiry.getMessage()).contains(normalized)
                || value(inquiry.getCategory()).contains(normalized);
    }

    private String value(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private IntegrationProvider providerForInquiry(Inquiry inquiry) {
        return switch (inquiry.getChannel()) {
            case FACEBOOK -> IntegrationProvider.FACEBOOK;
            case INSTAGRAM -> IntegrationProvider.INSTAGRAM;
            case WHATSAPP -> IntegrationProvider.WHATSAPP;
            case EMAIL -> IntegrationProvider.EMAIL;
            case SMS -> IntegrationProvider.SMS;
            case TELEGRAM -> IntegrationProvider.TELEGRAM;
            case WEBSITE_FORM, MANUAL -> IntegrationProvider.WEBSITE_FORM;
        };
    }
}
