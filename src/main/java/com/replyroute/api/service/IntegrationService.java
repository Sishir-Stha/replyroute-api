package com.replyroute.api.service;

import com.replyroute.api.dto.IntegrationDtos;
import com.replyroute.api.entity.IntegrationAccount;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.enums.IntegrationStatus;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.IntegrationAccountRepository;
import com.replyroute.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IntegrationService {
    private final IntegrationAccountRepository integrationAccountRepository;
    private final PermissionService permissionService;
    private final ApiMapper mapper;

    public List<IntegrationDtos.IntegrationDto> list(CurrentUser user) {
        permissionService.requireSuperAdmin(user);
        return integrationAccountRepository.findByCompanyIdOrderByProviderAsc(user.companyId()).stream()
                .map(mapper::toIntegrationDto)
                .toList();
    }

    @Transactional
    public IntegrationDtos.IntegrationDto connectPlaceholder(CurrentUser user, IntegrationProvider provider) {
        permissionService.requireSuperAdmin(user);
        var integration = integrationAccountRepository.findByCompanyIdAndProvider(user.companyId(), provider)
                .orElseGet(() -> {
                    var account = new IntegrationAccount();
                    account.setCompanyId(user.companyId());
                    account.setProvider(provider);
                    account.setDisplayName(provider.name());
                    return account;
                });
        integration.setStatus(provider == IntegrationProvider.WEBSITE_FORM ? IntegrationStatus.CONNECTED : IntegrationStatus.COMING_SOON);
        integration.setMetadata("{\"placeholder\":true}");
        return mapper.toIntegrationDto(integrationAccountRepository.save(integration));
    }

    @Transactional
    public IntegrationDtos.IntegrationDto disconnect(CurrentUser user, UUID id) {
        permissionService.requireSuperAdmin(user);
        var integration = integrationAccountRepository.findById(id)
                .filter(account -> account.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("Integration not found"));
        integration.setStatus(IntegrationStatus.DISCONNECTED);
        integration.setAccessTokenEncrypted(null);
        integration.setRefreshTokenEncrypted(null);
        return mapper.toIntegrationDto(integrationAccountRepository.save(integration));
    }
}
