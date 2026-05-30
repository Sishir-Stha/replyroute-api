package com.replyroute.api.repository;

import com.replyroute.api.entity.IntegrationAccount;
import com.replyroute.api.enums.IntegrationProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IntegrationAccountRepository extends JpaRepository<IntegrationAccount, UUID> {
    List<IntegrationAccount> findByCompanyIdOrderByProviderAsc(UUID companyId);
    Optional<IntegrationAccount> findByCompanyIdAndProvider(UUID companyId, IntegrationProvider provider);
}
