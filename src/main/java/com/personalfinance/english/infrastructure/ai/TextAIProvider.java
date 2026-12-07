package com.personalfinance.english.infrastructure.ai;

public interface TextAIProvider {
    String generateJson(String systemInstruction, String userPrompt);
    String getProviderName();
    String getModelName();
    boolean isConfigured();
}
