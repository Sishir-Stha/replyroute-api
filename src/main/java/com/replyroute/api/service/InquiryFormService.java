package com.replyroute.api.service;

import com.replyroute.api.dto.FormDtos;
import com.replyroute.api.entity.InquiryForm;
import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.FormStatus;
import com.replyroute.api.exception.BadRequestException;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.CompanyRepository;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.InquiryFormRepository;
import com.replyroute.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InquiryFormService {
    private final InquiryFormRepository inquiryFormRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final PermissionService permissionService;
    private final InquiryService inquiryService;
    private final ApiMapper mapper;

    public List<FormDtos.InquiryFormDto> list(CurrentUser user) {
        permissionService.requireFullAnalytics(user);
        var forms = user.isSuperAdmin()
                ? inquiryFormRepository.findByCompanyIdOrderByUpdatedAtDesc(user.companyId())
                : inquiryFormRepository.findByCompanyIdAndDepartmentIdOrderByUpdatedAtDesc(user.companyId(), user.departmentId());
        return forms.stream().map(mapper::toFormDto).toList();
    }

    @Transactional
    public FormDtos.InquiryFormDto create(CurrentUser user, FormDtos.InquiryFormRequest request) {
        permissionService.requireCanUseForms(user, request.departmentId());
        requireDepartment(user.companyId(), request.departmentId());
        var form = new InquiryForm();
        form.setCompanyId(user.companyId());
        form.setCreatedByUserId(user.id());
        apply(form, request);
        return mapper.toFormDto(inquiryFormRepository.save(form));
    }

    @Transactional
    public FormDtos.InquiryFormDto update(CurrentUser user, UUID id, FormDtos.InquiryFormRequest request) {
        var form = getForm(user, id);
        permissionService.requireCanUseForms(user, form.getDepartmentId());
        if (!user.isSuperAdmin() && !request.departmentId().equals(user.departmentId())) {
            throw new ForbiddenException("Department heads can only edit own department forms");
        }
        requireDepartment(user.companyId(), request.departmentId());
        apply(form, request);
        return mapper.toFormDto(inquiryFormRepository.save(form));
    }

    @Transactional
    public FormDtos.InquiryFormDto publish(CurrentUser user, UUID id) {
        var form = getForm(user, id);
        permissionService.requireCanUseForms(user, form.getDepartmentId());
        form.setStatus(FormStatus.PUBLISHED);
        return mapper.toFormDto(inquiryFormRepository.save(form));
    }

    @Transactional
    public FormDtos.InquiryFormDto unpublish(CurrentUser user, UUID id) {
        var form = getForm(user, id);
        permissionService.requireCanUseForms(user, form.getDepartmentId());
        form.setStatus(FormStatus.INACTIVE);
        return mapper.toFormDto(inquiryFormRepository.save(form));
    }

    @Transactional
    public void delete(CurrentUser user, UUID id) {
        var form = getForm(user, id);
        permissionService.requireCanUseForms(user, form.getDepartmentId());
        inquiryFormRepository.delete(form);
    }

    public FormDtos.PublicFormDto publicForm(String slug) {
        var form = inquiryFormRepository.findBySlugAndStatus(slug, FormStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Published form not found"));
        return mapper.toPublicFormDto(form);
    }

    @Transactional
    public FormDtos.PublicFormSubmissionResponse submitPublic(String slug, FormDtos.PublicFormSubmissionRequest request) {
        var form = inquiryFormRepository.findBySlugAndStatus(slug, FormStatus.PUBLISHED)
                .orElseThrow(() -> new BadRequestException("This form is not currently accepting responses"));
        var inquiry = inquiryService.createRoutedInquiry(
                form.getCompanyId(),
                request.customerName(),
                request.customerEmail(),
                request.customerPhone(),
                request.customerCompanyName(),
                request.message(),
                Channel.WEBSITE_FORM,
                form.getInquiryType(),
                form.getTitle(),
                "/f/" + form.getSlug(),
                null,
                null,
                null,
                request.fields() == null ? null : request.fields().toString()
        );
        var department = departmentRepository.findById(inquiry.getRoutedDepartmentId())
                .orElseThrow(() -> new NotFoundException("Routed department not found"));
        return new FormDtos.PublicFormSubmissionResponse(
                inquiry.getId(),
                department.getId(),
                department.getName(),
                "Your inquiry has been submitted and routed to " + department.getName() + "."
        );
    }

    private InquiryForm getForm(CurrentUser user, UUID id) {
        return inquiryFormRepository.findById(id)
                .filter(form -> form.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("Inquiry form not found"));
    }

    private void apply(InquiryForm form, FormDtos.InquiryFormRequest request) {
        form.setTitle(request.title().trim());
        form.setSlug(request.slug().trim().toLowerCase());
        form.setDescription(request.description());
        form.setDepartmentId(request.departmentId());
        form.setInquiryType(request.inquiryType().trim());
        form.setFields(request.fields());
        form.setStatus(request.status() == null ? FormStatus.DRAFT : request.status());
    }

    private void requireDepartment(UUID companyId, UUID departmentId) {
        departmentRepository.findById(departmentId)
                .filter(department -> department.getCompanyId().equals(companyId))
                .orElseThrow(() -> new NotFoundException("Department not found"));
    }

    public UUID publicCompanyId() {
        return companyRepository.findBySlug("yeti-airlines-demo")
                .or(() -> companyRepository.findFirstByActiveTrueOrderByCreatedAtAsc())
                .orElseThrow(() -> new NotFoundException("Company not configured"))
                .getId();
    }
}
