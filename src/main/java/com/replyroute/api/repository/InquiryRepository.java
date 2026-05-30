package com.replyroute.api.repository;

import com.replyroute.api.entity.Inquiry;
import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.enums.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InquiryRepository extends JpaRepository<Inquiry, UUID>, JpaSpecificationExecutor<Inquiry> {
    List<Inquiry> findByCompanyIdOrderByCreatedAtDesc(UUID companyId);
    List<Inquiry> findByCompanyIdAndAssignedDepartmentIdOrderByCreatedAtDesc(UUID companyId, UUID assignedDepartmentId);
    Optional<Inquiry> findByIdAndCompanyId(UUID id, UUID companyId);
    long countByCompanyId(UUID companyId);
    long countByCompanyIdAndAssignedDepartmentId(UUID companyId, UUID assignedDepartmentId);
    long countByCompanyIdAndStatus(UUID companyId, InquiryStatus status);
    long countByCompanyIdAndAssignedDepartmentIdAndStatus(UUID companyId, UUID assignedDepartmentId, InquiryStatus status);
    long countByCompanyIdAndChannel(UUID companyId, Channel channel);
    long countByCompanyIdAndAssignedDepartmentIdAndChannel(UUID companyId, UUID assignedDepartmentId, Channel channel);
    long countByCompanyIdAndPriority(UUID companyId, Priority priority);
    long countByCompanyIdAndCreatedAtBetween(UUID companyId, Instant start, Instant end);
    boolean existsByCompanyIdAndExternalMessageId(UUID companyId, String externalMessageId);
}
