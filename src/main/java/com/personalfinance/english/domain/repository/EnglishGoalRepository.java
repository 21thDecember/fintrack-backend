package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishGoalRepository extends JpaRepository<EnglishGoal, UUID> {
    List<EnglishGoal> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<EnglishGoal> findAllByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, String status);
    Optional<EnglishGoal> findByIdAndUserId(UUID id, UUID userId);
}
