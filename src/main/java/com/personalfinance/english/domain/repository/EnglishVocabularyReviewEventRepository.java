package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishVocabularyReviewEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EnglishVocabularyReviewEventRepository extends JpaRepository<EnglishVocabularyReviewEvent, UUID> {
    List<EnglishVocabularyReviewEvent> findTop20ByUserIdOrderByReviewedAtDesc(UUID userId);
}
