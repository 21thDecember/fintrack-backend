package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishWritingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishWritingRecordRepository extends JpaRepository<EnglishWritingRecord, UUID> {
    List<EnglishWritingRecord> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<EnglishWritingRecord> findByIdAndUserId(UUID id, UUID userId);
}
