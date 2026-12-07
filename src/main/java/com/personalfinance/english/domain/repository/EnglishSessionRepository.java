package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.enums.EnglishSkill;
import com.personalfinance.english.domain.model.EnglishSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishSessionRepository extends JpaRepository<EnglishSession, UUID> {
    Optional<EnglishSession> findByIdAndUserId(UUID id, UUID userId);
    List<EnglishSession> findTop5ByUserIdOrderByStartedAtDesc(UUID userId);

    @Query("SELECT s FROM EnglishSession s WHERE s.userId = :userId " +
           "AND (:skill IS NULL OR s.skill = :skill) " +
           "AND (:status IS NULL OR s.status = :status)")
    Page<EnglishSession> searchSessions(
            @Param("userId") UUID userId,
            @Param("skill") EnglishSkill skill,
            @Param("status") String status,
            Pageable pageable
    );

    @Query("SELECT s FROM EnglishSession s WHERE s.userId = :userId AND s.status = 'COMPLETED' " +
           "AND s.completedAt >= :from AND s.completedAt <= :to")
    List<EnglishSession> findCompletedBetween(
            @Param("userId") UUID userId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to
    );
}
