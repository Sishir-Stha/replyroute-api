package com.replyroute.api.repository;

import com.replyroute.api.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findBySlug(String slug);
    Optional<Company> findFirstByActiveTrueOrderByCreatedAtAsc();
}
