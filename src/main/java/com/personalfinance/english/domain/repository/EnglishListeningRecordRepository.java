package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishListeningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EnglishListeningRecordRepository extends JpaRepository<EnglishListeningRecord, UUID> {
    List<EnglishListeningRecord> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);
}
