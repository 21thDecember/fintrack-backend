package com.personalfinance.english.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.common.exception.ResourceNotFoundException;
import com.personalfinance.common.util.DateTimeUtil;
import com.personalfinance.common.util.SecurityUtils;
import com.personalfinance.english.domain.model.*;
import com.personalfinance.english.domain.repository.*;
import com.personalfinance.english.infrastructure.ai.EnglishAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnglishPracticeReviewService {

    private final EnglishListeningRecordRepository listeningRepository;
    private final EnglishSpeakingRecordRepository speakingRepository;
    private final EnglishWeeklyReviewRepository weeklyReviewRepository;
    private final EnglishService englishService;
    private final EnglishAIService aiService;
    private final ObjectMapper objectMapper;

    // --- Listening (Milestone 5) ---
    @Transactional(readOnly = true)
    public List<EnglishListeningRecord> getListeningRecords() {
        return listeningRepository.findTop20ByUserIdOrderByCreatedAtDesc(SecurityUtils.getCurrentUserId());
    }

    @Transactional
    public EnglishListeningRecord saveAndAnalyzeListening(String title, String audioUrl, String transcript, String mode, boolean runAi) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EnglishListeningRecord record = EnglishListeningRecord.builder()
                .userId(userId)
                .title(title != null && !title.isBlank() ? title.trim() : "Bài nghe mới")
                .audioUrl(audioUrl)
                .transcript(transcript)
                .mode(mode != null ? mode : "INTENSIVE")
                .build();
        record = listeningRepository.save(record);

        if (runAi) {
            String systemPrompt = """
                You are an English listening coach. Analyze the transcript and return valid JSON only:
                {
                  "keyPhrases": [{"phrase": "...", "meaning": "..."}],
                  "listeningChallenges": ["..."],
                  "shadowingTips": "...",
                  "questions": [
                    {"question": "...", "options": ["A. ...", "B. ...", "C. ...", "D. ..."], "correctIndex": 0}
                  ]
                }
                """;
            String json = aiService.executeTask(userId, "LISTENING_ANALYZE", systemPrompt, "Mode: " + record.getMode() + "\nTranscript:\n" + transcript);
            record.setAnalysisJson(json);
            record = listeningRepository.save(record);
        }
        return record;
    }

    // --- Speaking (Milestone 6) ---
    @Transactional(readOnly = true)
    public List<EnglishSpeakingRecord> getSpeakingRecords() {
        return speakingRepository.findTop20ByUserIdOrderByCreatedAtDesc(SecurityUtils.getCurrentUserId());
    }

    @Transactional
    public EnglishSpeakingRecord saveAndFeedbackSpeaking(String topic, String mode, String transcript, Integer durationSeconds, Integer selfRating, boolean runAi) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String safeTopic = topic != null && !topic.isBlank() ? topic.trim() : "Free Talk";
        int attempt = (int) speakingRepository.countByUserIdAndTopic(userId, safeTopic) + 1;

        EnglishSpeakingRecord record = EnglishSpeakingRecord.builder()
                .userId(userId)
                .topic(safeTopic)
                .mode(mode != null ? mode : "FREE_TALK")
                .transcript(transcript)
                .durationSeconds(durationSeconds != null ? durationSeconds : 0)
                .selfRating(selfRating)
                .attemptNumber(attempt)
                .build();
        record = speakingRepository.save(record);

        if (runAi) {
            String systemPrompt = """
                You are an English speaking coach for a Vietnamese software engineer.
                IMPORTANT: You only have the text transcript, NOT the audio. Do NOT claim to assess pronunciation, accent, or intonation.
                Return valid JSON only:
                {
                  "communicationEffectiveness": "...",
                  "correctedTranscript": "...",
                  "naturalPhrases": [{"original": "...", "natural": "..."}],
                  "nextPractice": "..."
                }
                """;
            String userPrompt = "Topic: " + safeTopic + "\nMode: " + record.getMode() + "\nTranscript:\n" + transcript;
            String json = aiService.executeTask(userId, "SPEAKING_FEEDBACK", systemPrompt, userPrompt);
            record.setFeedbackJson(json);
            record = speakingRepository.save(record);
        }
        return record;
    }

    // --- Weekly Review (Milestone 7) ---
    @Transactional(readOnly = true)
    public List<EnglishWeeklyReview> getWeeklyReviews() {
        return weeklyReviewRepository.findTop10ByUserIdOrderByWeekStartDesc(SecurityUtils.getCurrentUserId());
    }

    @Transactional
    public EnglishWeeklyReview generateWeeklyReview(boolean runAi) {
        UUID userId = SecurityUtils.getCurrentUserId();
        LocalDate todayVn = LocalDate.now(DateTimeUtil.ZONE_VN);
        LocalDate weekStart = todayVn.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);

        Map<String, Object> dashboard = englishService.getDashboard();
        String metricsJson;
        try {
            metricsJson = objectMapper.writeValueAsString(dashboard);
        } catch (Exception e) {
            metricsJson = "{}";
        }

        EnglishWeeklyReview review = EnglishWeeklyReview.builder()
                .userId(userId)
                .weekStart(weekStart)
                .weekEnd(weekEnd)
                .aggregatedMetricsJson(metricsJson)
                .status("DRAFT")
                .build();
        review = weeklyReviewRepository.save(review);

        if (runAi) {
            String systemPrompt = """
                You are an English learning coach. Generate a factual weekly review grounded strictly in the provided metrics JSON. Do not fabricate any sessions or numbers.
                Return valid JSON only:
                {
                  "recap": "...",
                  "strengths": ["..."],
                  "difficulties": ["..."],
                  "nextWeekFocus": "...",
                  "actionItems": ["...", "...", "..."]
                }
                """;
            String json = aiService.executeTask(userId, "WEEKLY_REVIEW", systemPrompt, "Weekly metrics:\n" + metricsJson);
            review.setGeneratedReviewJson(json);
            review = weeklyReviewRepository.save(review);
        }
        return review;
    }

    @Transactional
    public EnglishWeeklyReview updateWeeklyReview(UUID id, String userEditedContent, String status) {
        EnglishWeeklyReview review = weeklyReviewRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Weekly Review", id));
        if (userEditedContent != null) review.setUserEditedContent(userEditedContent);
        if (status != null) review.setStatus(status);
        return weeklyReviewRepository.save(review);
    }

    // --- Vocabulary AI Lookup ---
    public Map<String, Object> lookupVocabulary(String term) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String systemPrompt = """
            You are an English-Vietnamese dictionary and language coach.
            Look up the given English word or phrase and return valid JSON only with all fields:
            {
              "partOfSpeech": "Noun / Verb / Adjective / Adverb / Phrase / Idiom",
              "pronunciationText": "/IPA pronunciation/",
              "meaningVietnamese": "Nghĩa tiếng Việt ngắn gọn, chính xác",
              "definitionEnglish": "Clear English definition",
              "collocations": "- Collocation 1\\n- Collocation 2\\n- Collocation 3",
              "wordFamily": "- Word 1 (pos): Nghĩa tiếng Việt\\n- Word 2 (pos): Nghĩa tiếng Việt",
              "exampleSentence": "A natural, practical example sentence using the word/phrase.",
              "learnerExample": "A relatable personal/workplace example sentence (e.g. software engineering or daily life).",
              "synonyms": "- Synonym 1\\n- Synonym 2\\n- Synonym 3"
            }
            """;
        String json = aiService.executeTask(userId, "VOCAB_LOOKUP", systemPrompt, "Term: " + term);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);
            return parsed;
        } catch (Exception e) {
            return Map.of(
                    "pronunciationText", "",
                    "meaningVietnamese", "",
                    "definitionEnglish", json,
                    "exampleSentence", ""
            );
        }
    }

    // --- Quick Sentence Fixer ---
    public Map<String, Object> fixSentence(String sentence, String tone) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String systemPrompt = """
            You are an expert English grammar editor and writing coach.
            Analyze the user's single sentence, fix any grammar/word-choice/phrasing issues, explain what was corrected clearly in English, and provide 3 alternative ways to say it.
            Return valid JSON only:
            {
              "corrected": "Grammatically correct and natural version of the sentence.",
              "explanation": "Concise explanation of the grammar or phrasing fix.",
              "grammarPoints": ["Point 1", "Point 2"],
              "alternatives": [
                {"style": "Natural", "sentence": "..."},
                {"style": "Professional", "sentence": "..."},
                {"style": "Concise", "sentence": "..."}
              ]
            }
            """;
        String userPrompt = "Target tone: " + (tone != null && !tone.isBlank() ? tone : "Natural")
                + "\nSentence: " + sentence;
        String json = aiService.executeTask(userId, "SENTENCE_FIX", systemPrompt, userPrompt);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);
            return parsed;
        } catch (Exception e) {
            return Map.of(
                    "corrected", json,
                    "explanation", "",
                    "grammarPoints", List.of(),
                    "alternatives", List.of()
            );
        }
    }

    // --- Vietnamese to English Writer ---
    public Map<String, Object> translateViToEn(String text, String tone) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String systemPrompt = """
            You are a bilingual English-Vietnamese communication coach.
            Translate and adapt the user's Vietnamese sentence or idea into natural, idiomatic English.
            Return valid JSON only:
            {
              "primary": "Best natural English version matching the requested tone.",
              "nuanceNote": "Brief note on tone or usage in English.",
              "alternatives": [
                {"style": "Natural", "sentence": "..."},
                {"style": "Professional", "sentence": "..."},
                {"style": "Concise", "sentence": "..."}
              ],
              "keyPhrases": [
                {"phrase": "...", "meaning": "..."}
              ]
            }
            """;
        String userPrompt = "Target tone: " + (tone != null && !tone.isBlank() ? tone : "Natural")
                + "\nVietnamese text: " + text;
        String json = aiService.executeTask(userId, "VI_TO_EN", systemPrompt, userPrompt);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(json, Map.class);
            return parsed;
        } catch (Exception e) {
            return Map.of(
                    "primary", json,
                    "nuanceNote", "",
                    "alternatives", List.of(),
                    "keyPhrases", List.of()
            );
        }
    }
}
