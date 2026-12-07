package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishWeeklyReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishWeeklyReviewRepository extends JpaRepository<EnglishWeeklyReview, UUID> {
    List<EnglishWeeklyReview> findTop10ByUserIdOrderByWeekStartDesc(UUID userId);
    Optional<EnglishWeeklyReview> findByIdAndUserId(UUID id, UUID userId);
}
