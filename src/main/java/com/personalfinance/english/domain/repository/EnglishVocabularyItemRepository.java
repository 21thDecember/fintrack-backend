package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishVocabularyItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishVocabularyItemRepository extends JpaRepository<EnglishVocabularyItem, UUID> {
    Optional<EnglishVocabularyItem> findByIdAndUserId(UUID id, UUID userId);
    long countByUserIdAndStatusAndNextReviewAtLessThanEqual(UUID userId, String status, OffsetDateTime now);

    @Query("SELECT v FROM EnglishVocabularyItem v WHERE v.userId = :userId " +
           "AND (:status IS NULL OR v.status = :status) " +
           "AND (:keyword IS NULL OR LOWER(v.term) LIKE :keyword OR LOWER(v.meaningVietnamese) LIKE :keyword)")
    Page<EnglishVocabularyItem> searchVocabulary(
            @Param("userId") UUID userId,
            @Param("status") String status,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("SELECT v FROM EnglishVocabularyItem v WHERE v.userId = :userId AND v.status = 'ACTIVE' " +
           "AND v.nextReviewAt <= :now ORDER BY v.nextReviewAt ASC")
    List<EnglishVocabularyItem> findDueQueue(@Param("userId") UUID userId, @Param("now") OffsetDateTime now, Pageable pageable);
}
