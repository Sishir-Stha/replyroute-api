package com.replyroute.api.repository;

import com.replyroute.api.entity.InquiryTimeline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InquiryTimelineRepository extends JpaRepository<InquiryTimeline, UUID> {
    List<InquiryTimeline> findByInquiryIdOrderByCreatedAtAsc(UUID inquiryId);
}
