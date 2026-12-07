package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishGrammarError;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnglishGrammarErrorRepository extends JpaRepository<EnglishGrammarError, UUID> {
    List<EnglishGrammarError> findAllByUserIdOrderByLastSeenAtDesc(UUID userId);
    Optional<EnglishGrammarError> findByIdAndUserId(UUID id, UUID userId);
}
