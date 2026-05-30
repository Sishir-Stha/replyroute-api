package com.replyroute.api.repository;

import com.replyroute.api.entity.ExternalMessageLog;
import com.replyroute.api.enums.IntegrationProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ExternalMessageLogRepository extends JpaRepository<ExternalMessageLog, UUID> {
    Optional<ExternalMessageLog> findByCompanyIdAndProviderAndExternalMessageId(UUID companyId, IntegrationProvider provider, String externalMessageId);
}
