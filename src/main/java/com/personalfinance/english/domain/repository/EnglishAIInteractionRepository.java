package com.personalfinance.english.domain.repository;

import com.personalfinance.english.domain.model.EnglishAIInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EnglishAIInteractionRepository extends JpaRepository<EnglishAIInteraction, UUID> {
}
