package com.replyroute.api.entity;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.enums.Priority;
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
@Table(name = "inquiries")
public class Inquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false)
    private String customerName;

    private String customerEmail;
    private String customerPhone;
    private String customerCompanyName;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Channel channel;

    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(nullable = false)
    private UUID routedDepartmentId;

    @Column(nullable = false)
    private UUID assignedDepartmentId;

    private UUID assignedOwnerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InquiryStatus status = InquiryStatus.NEW;

    private String sourcePage;
    private String leadSource;
    private UUID matchedRuleId;

    @Column(columnDefinition = "text")
    private String matchedKeywords;

    @Column(nullable = false)
    private int confidence;

    @Column(columnDefinition = "text")
    private String routingReason;

    @Column(columnDefinition = "text")
    private String nextAction;

    @Column(nullable = false)
    private boolean routingOverridden = false;

    private Instant slaDeadline;
    private Instant firstResponseAt;
    private Instant lastResponseAt;
    private Instant resolvedAt;
    private String externalConversationId;
    private String externalMessageId;
    private String externalSenderId;

    @Column(columnDefinition = "text")
    private String rawPayload;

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
