package com.replyroute.api.entity;

import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.enums.IntegrationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "integration_accounts")
public class IntegrationAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID companyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntegrationProvider provider;

    @Column(nullable = false)
    private String displayName;

    private String externalAccountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IntegrationStatus status = IntegrationStatus.DISCONNECTED;

    @Column(columnDefinition = "text")
    private String accessTokenEncrypted;

    @Column(columnDefinition = "text")
    private String refreshTokenEncrypted;

    private Instant tokenExpiresAt;
    private String webhookVerifyToken;

    @Column(columnDefinition = "text")
    private String metadata;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
