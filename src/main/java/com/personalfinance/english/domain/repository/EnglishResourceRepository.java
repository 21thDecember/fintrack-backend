package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishResourceRepository extends JpaRepository<EnglishResource, UUID> {
    Optional<EnglishResource> findByIdAndUserId(UUID id, UUID userId);
    List<EnglishResource> findTop5ByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, String status);

    @Query("SELECT r FROM EnglishResource r WHERE r.userId = :userId AND r.status = 'ACTIVE' " +
           "AND (:resourceType IS NULL OR r.resourceType = :resourceType) " +
           "AND (:keyword IS NULL OR LOWER(r.title) LIKE :keyword OR LOWER(r.tags) LIKE :keyword)")
    Page<EnglishResource> searchResources(
            @Param("userId") UUID userId,
            @Param("resourceType") String resourceType,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
