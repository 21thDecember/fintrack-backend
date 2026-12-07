package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishReadingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishReadingRecordRepository extends JpaRepository<EnglishReadingRecord, UUID> {
    List<EnglishReadingRecord> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<EnglishReadingRecord> findByIdAndUserId(UUID id, UUID userId);
}
