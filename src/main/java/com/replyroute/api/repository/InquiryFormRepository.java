package com.replyroute.api.repository;

import com.replyroute.api.entity.InquiryForm;
import com.replyroute.api.enums.FormStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InquiryFormRepository extends JpaRepository<InquiryForm, UUID> {
    List<InquiryForm> findByCompanyIdOrderByUpdatedAtDesc(UUID companyId);
    List<InquiryForm> findByCompanyIdAndDepartmentIdOrderByUpdatedAtDesc(UUID companyId, UUID departmentId);
    Optional<InquiryForm> findByCompanyIdAndSlug(UUID companyId, String slug);
    Optional<InquiryForm> findBySlugAndStatus(String slug, FormStatus status);
}
