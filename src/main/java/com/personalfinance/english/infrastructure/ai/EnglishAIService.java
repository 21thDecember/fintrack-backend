package com.personalfinance.english.infrastructure.ai;

import com.personalfinance.english.domain.model.EnglishAIInteraction;
import com.personalfinance.english.domain.repository.EnglishAIInteractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnglishAIService {

    private final TextAIProvider textAIProvider;
    private final EnglishAIInteractionRepository interactionRepository;

    public String executeTask(UUID userId, String task, String systemInstruction, String userPrompt) {
        long start = System.currentTimeMillis();
        String status = "SUCCESS";
        String errorMessage = null;
        try {
            return textAIProvider.generateJson(systemInstruction, userPrompt);
        } catch (Exception e) {
            status = "FAILED";
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            interactionRepository.save(EnglishAIInteraction.builder()
                    .userId(userId)
                    .task(task)
                    .provider(textAIProvider.getProviderName())
                    .model(textAIProvider.getModelName())
                    .status(status)
                    .durationMs(duration)
                    .errorMessage(errorMessage)
                    .build());
        }
    }
}
