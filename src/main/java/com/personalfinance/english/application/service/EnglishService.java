package com.personalfinance.english.application.service;

import com.personalfinance.common.exception.ResourceNotFoundException;
import com.personalfinance.common.response.PageResponse;
import com.personalfinance.common.util.DateTimeUtil;
import com.personalfinance.common.util.SecurityUtils;
import com.personalfinance.english.domain.enums.EnglishSessionMode;
import com.personalfinance.english.domain.enums.EnglishSkill;
import com.personalfinance.english.domain.model.*;
import com.personalfinance.english.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EnglishService {

    private final EnglishGoalRepository goalRepository;
    private final EnglishResourceRepository resourceRepository;
    private final EnglishSessionRepository sessionRepository;
    private final EnglishVocabularyItemRepository vocabularyRepository;
    private final EnglishVocabularyReviewEventRepository reviewEventRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard() {
        UUID userId = SecurityUtils.getCurrentUserId();
        LocalDate todayVn = LocalDate.now(DateTimeUtil.ZONE_VN);
        OffsetDateTime weekStart = DateTimeUtil.startOfWeek(todayVn);
        OffsetDateTime weekEnd = DateTimeUtil.endOfWeek(todayVn);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        List<EnglishSession> weekSessions = sessionRepository.findCompletedBetween(userId, weekStart, weekEnd);
        int totalMinutesThisWeek = weekSessions.stream()
                .mapToInt(s -> (s.getDurationSeconds() != null ? s.getDurationSeconds() : 0) / 60)
                .sum();

        Map<String, Integer> minutesBySkill = new LinkedHashMap<>();
        for (EnglishSkill skill : EnglishSkill.values()) {
            minutesBySkill.put(skill.name(), 0);
        }
        for (EnglishSession s : weekSessions) {
            int mins = (s.getDurationSeconds() != null ? s.getDurationSeconds() : 0) / 60;
            minutesBySkill.merge(s.getSkill().name(), mins, Integer::sum);
        }

        long dueReviewCount = vocabularyRepository.countByUserIdAndStatusAndNextReviewAtLessThanEqual(userId, "ACTIVE", now);
        List<EnglishGoal> activeGoals = goalRepository.findAllByUserIdAndStatusOrderByCreatedAtDesc(userId, "ACTIVE");
        List<EnglishResource> recentResources = resourceRepository.findTop5ByUserIdAndStatusOrderByCreatedAtDesc(userId, "ACTIVE");
        List<EnglishSession> recentSessions = sessionRepository.findTop5ByUserIdOrderByStartedAtDesc(userId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sessionsCompletedThisWeek", weekSessions.size());
        result.put("minutesThisWeek", totalMinutesThisWeek);
        result.put("minutesBySkill", minutesBySkill);
        result.put("dueReviewCount", dueReviewCount);
        result.put("activeGoals", activeGoals);
        result.put("recentResources", recentResources);
        result.put("recentSessions", recentSessions);
        return result;
    }

    // --- Goals ---
    @Transactional(readOnly = true)
    public List<EnglishGoal> getGoals() {
        return goalRepository.findAllByUserIdOrderByCreatedAtDesc(SecurityUtils.getCurrentUserId());
    }

    @Transactional
    public EnglishGoal createGoal(EnglishGoal req) {
        req.setId(null);
        req.setUserId(SecurityUtils.getCurrentUserId());
        if (req.getStatus() == null) req.setStatus("ACTIVE");
        return goalRepository.save(req);
    }

    @Transactional
    public EnglishGoal updateGoal(UUID id, EnglishGoal req) {
        EnglishGoal goal = goalRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Mục tiêu English", id));
        goal.setTitle(req.getTitle());
        goal.setDescription(req.getDescription());
        if (req.getTargetType() != null) goal.setTargetType(req.getTargetType());
        if (req.getTargetValue() != null) goal.setTargetValue(req.getTargetValue());
        if (req.getTargetUnit() != null) goal.setTargetUnit(req.getTargetUnit());
        if (req.getStatus() != null) goal.setStatus(req.getStatus());
        return goalRepository.save(goal);
    }

    // --- Resources ---
    @Transactional(readOnly = true)
    public PageResponse<EnglishResource> getResources(int page, int size, String resourceType, String keyword) {
        String pattern = (keyword != null && !keyword.trim().isEmpty()) ? "%" + keyword.trim().toLowerCase() + "%" : null;
        Page<EnglishResource> p = resourceRepository.searchResources(
                SecurityUtils.getCurrentUserId(),
                (resourceType != null && !resourceType.isEmpty()) ? resourceType : null,
                pattern,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return PageResponse.of(p, p.getContent());
    }

    @Transactional
    public EnglishResource createResource(EnglishResource req) {
        req.setId(null);
        req.setUserId(SecurityUtils.getCurrentUserId());
        if (req.getStatus() == null) req.setStatus("ACTIVE");
        return resourceRepository.save(req);
    }

    @Transactional
    public void deleteResource(UUID id) {
        EnglishResource res = resourceRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Tài liệu", id));
        res.setStatus("ARCHIVED");
        resourceRepository.save(res);
    }

    // --- Sessions ---
    @Transactional(readOnly = true)
    public PageResponse<EnglishSession> getSessions(int page, int size, EnglishSkill skill, String status) {
        Page<EnglishSession> p = sessionRepository.searchSessions(
                SecurityUtils.getCurrentUserId(),
                skill,
                (status != null && !status.isEmpty()) ? status : null,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startedAt"))
        );
        return PageResponse.of(p, p.getContent());
    }

    @Transactional
    public EnglishSession createSession(EnglishSession req) {
        req.setId(null);
        req.setUserId(SecurityUtils.getCurrentUserId());
        if (req.getMode() == null) req.setMode(EnglishSessionMode.EXTENSIVE);
        if (req.getStatus() == null) req.setStatus("STARTED");
        if ("COMPLETED".equals(req.getStatus()) && req.getCompletedAt() == null) {
            req.setCompletedAt(OffsetDateTime.now(ZoneOffset.UTC));
        }
        return sessionRepository.save(req);
    }

    @Transactional
    public EnglishSession completeSession(UUID id, Integer durationSeconds, Integer selfRating, String difficulty, String outcomeNotes) {
        EnglishSession session = sessionRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Phiên học", id));
        session.setStatus("COMPLETED");
        session.setCompletedAt(OffsetDateTime.now(ZoneOffset.UTC));
        if (durationSeconds != null) session.setDurationSeconds(durationSeconds);
        if (selfRating != null) session.setSelfRating(selfRating);
        if (difficulty != null) session.setDifficulty(difficulty);
        if (outcomeNotes != null) session.setOutcomeNotes(outcomeNotes);
        return sessionRepository.save(session);
    }

    // --- Vocabulary & Spaced Repetition ---
    @Transactional(readOnly = true)
    public PageResponse<EnglishVocabularyItem> getVocabulary(int page, int size, String status, String keyword) {
        String pattern = (keyword != null && !keyword.trim().isEmpty()) ? "%" + keyword.trim().toLowerCase() + "%" : null;
        Page<EnglishVocabularyItem> p = vocabularyRepository.searchVocabulary(
                SecurityUtils.getCurrentUserId(),
                (status != null && !status.isEmpty()) ? status : null,
                pattern,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return PageResponse.of(p, p.getContent());
    }

    @Transactional
    public EnglishVocabularyItem createVocabulary(EnglishVocabularyItem req) {
        req.setId(null);
        req.setUserId(SecurityUtils.getCurrentUserId());
        req.setNormalizedTerm(req.getTerm().trim().toLowerCase());
        if (req.getItemType() == null) req.setItemType("WORD");
        if (req.getConfidence() == null) req.setConfidence(1);
        if (req.getIntervalDays() == null) req.setIntervalDays(0);
        if (req.getReviewCount() == null) req.setReviewCount(0);
        if (req.getLapseCount() == null) req.setLapseCount(0);
        if (req.getStatus() == null) req.setStatus("ACTIVE");
        if (req.getNextReviewAt() == null) req.setNextReviewAt(OffsetDateTime.now(ZoneOffset.UTC));
        return vocabularyRepository.save(req);
    }

    @Transactional
    public EnglishVocabularyItem updateVocabulary(UUID id, EnglishVocabularyItem req) {
        EnglishVocabularyItem item = vocabularyRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Từ vựng", id));
        if (req.getTerm() != null && !req.getTerm().isBlank()) {
            item.setTerm(req.getTerm().trim());
            item.setNormalizedTerm(req.getTerm().trim().toLowerCase());
        }
        if (req.getPartOfSpeech() != null) item.setPartOfSpeech(req.getPartOfSpeech());
        if (req.getPronunciationText() != null) item.setPronunciationText(req.getPronunciationText());
        if (req.getMeaningVietnamese() != null) item.setMeaningVietnamese(req.getMeaningVietnamese());
        if (req.getDefinitionEnglish() != null) item.setDefinitionEnglish(req.getDefinitionEnglish());
        if (req.getCollocations() != null) item.setCollocations(req.getCollocations());
        if (req.getWordFamily() != null) item.setWordFamily(req.getWordFamily());
        if (req.getExampleSentence() != null) item.setExampleSentence(req.getExampleSentence());
        if (req.getLearnerExample() != null) item.setLearnerExample(req.getLearnerExample());
        if (req.getSynonyms() != null) item.setSynonyms(req.getSynonyms());
        if (req.getNextReviewAt() != null) item.setNextReviewAt(req.getNextReviewAt());
        if (req.getIntervalDays() != null) item.setIntervalDays(req.getIntervalDays());
        if (req.getStatus() != null) item.setStatus(req.getStatus());
        return vocabularyRepository.save(item);
    }

    @Transactional
    public void deleteVocabulary(UUID id) {
        EnglishVocabularyItem item = vocabularyRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Từ vựng", id));
        vocabularyRepository.delete(item);
    }

    @Transactional
    public EnglishVocabularyItem archiveVocabulary(UUID id) {
        EnglishVocabularyItem item = vocabularyRepository.findByIdAndUserId(id, SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Từ vựng", id));
        item.setStatus("ARCHIVED");
        return vocabularyRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<EnglishVocabularyItem> getReviewQueue(int limit) {
        return vocabularyRepository.findDueQueue(
                SecurityUtils.getCurrentUserId(),
                OffsetDateTime.now(ZoneOffset.UTC),
                PageRequest.of(0, Math.max(1, Math.min(limit, 50)))
        );
    }

    @Transactional
    public EnglishVocabularyItem submitReviewAnswer(UUID vocabularyId, String result, String reviewMode) {
        UUID userId = SecurityUtils.getCurrentUserId();
        EnglishVocabularyItem item = vocabularyRepository.findByIdAndUserId(vocabularyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Từ vựng", vocabularyId));

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        int currentInterval = item.getIntervalDays() != null ? item.getIntervalDays() : 0;
        int nextInterval;

        int[] stages = {1, 3, 7, 14, 30};
        int stageIndex = 0;
        for (int i = 0; i < stages.length; i++) {
            if (currentInterval >= stages[i]) {
                stageIndex = i + 1;
            }
        }

        switch (result != null ? result.toUpperCase() : "GOOD") {
            case "AGAIN":
                nextInterval = 1;
                item.setLapseCount((item.getLapseCount() != null ? item.getLapseCount() : 0) + 1);
                break;
            case "HARD":
                nextInterval = stages[Math.max(0, stageIndex - 1)];
                break;
            case "EASY":
                nextInterval = stages[Math.min(stages.length - 1, stageIndex + 1)];
                break;
            case "GOOD":
            default:
                nextInterval = stages[Math.min(stages.length - 1, stageIndex)];
                break;
        }

        OffsetDateTime nextReviewAt = now.plusDays(nextInterval);
        item.setIntervalDays(nextInterval);
        item.setReviewCount((item.getReviewCount() != null ? item.getReviewCount() : 0) + 1);
        item.setNextReviewAt(nextReviewAt);
        if (nextInterval >= 30) {
            item.setStatus("MASTERED");
        }
        EnglishVocabularyItem saved = vocabularyRepository.save(item);

        EnglishVocabularyReviewEvent event = EnglishVocabularyReviewEvent.builder()
                .userId(userId)
                .vocabularyItemId(saved.getId())
                .reviewMode(reviewMode != null ? reviewMode : "EN_TO_MEANING")
                .result(result != null ? result.toUpperCase() : "GOOD")
                .reviewedAt(now)
                .nextReviewAt(nextReviewAt)
                .build();
        reviewEventRepository.save(event);

        return saved;
    }
}
