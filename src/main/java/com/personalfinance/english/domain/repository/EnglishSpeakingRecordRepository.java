package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishSpeakingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EnglishSpeakingRecordRepository extends JpaRepository<EnglishSpeakingRecord, UUID> {
    List<EnglishSpeakingRecord> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);
    long countByUserIdAndTopic(UUID userId, String topic);
}
