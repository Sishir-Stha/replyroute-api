package com.replyroute.api.repository;

import com.replyroute.api.entity.InquiryNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InquiryNoteRepository extends JpaRepository<InquiryNote, UUID> {
    List<InquiryNote> findByInquiryIdOrderByCreatedAtAsc(UUID inquiryId);
}
