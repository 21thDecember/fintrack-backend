package com.personalfinance.english.presentation.controller;

import com.personalfinance.common.response.ApiResponse;
import com.personalfinance.common.response.PageResponse;
import com.personalfinance.english.application.service.EnglishPracticeReviewService;
import com.personalfinance.english.application.service.EnglishReadingWritingService;
import com.personalfinance.english.application.service.EnglishService;
import com.personalfinance.english.domain.enums.EnglishSkill;
import com.personalfinance.english.domain.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/english")
@RequiredArgsConstructor
public class EnglishController {

    private final EnglishService englishService;
    private final EnglishReadingWritingService readingWritingService;
    private final EnglishPracticeReviewService practiceReviewService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard() {
        return ApiResponse.success(englishService.getDashboard());
    }

    // --- Goals ---
    @GetMapping("/goals")
    public ApiResponse<List<EnglishGoal>> getGoals() {
        return ApiResponse.success(englishService.getGoals());
    }

    @PostMapping("/goals")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnglishGoal> createGoal(@RequestBody EnglishGoal request) {
        return ApiResponse.success("Tạo mục tiêu thành công", englishService.createGoal(request));
    }

    @PutMapping("/goals/{id}")
    public ApiResponse<EnglishGoal> updateGoal(@PathVariable UUID id, @RequestBody EnglishGoal request) {
        return ApiResponse.success("Cập nhật mục tiêu thành công", englishService.updateGoal(id, request));
    }

    // --- Resources ---
    @GetMapping("/resources")
    public ApiResponse<PageResponse<EnglishResource>> getResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(englishService.getResources(page, size, resourceType, keyword));
    }

    @PostMapping("/resources")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnglishResource> createResource(@RequestBody EnglishResource request) {
        return ApiResponse.success("Thêm tài liệu thành công", englishService.createResource(request));
    }

    @DeleteMapping("/resources/{id}")
    public ApiResponse<Void> deleteResource(@PathVariable UUID id) {
        englishService.deleteResource(id);
        return ApiResponse.success("Đã xóa tài liệu", null);
    }

    // --- Sessions ---
    @GetMapping("/sessions")
    public ApiResponse<PageResponse<EnglishSession>> getSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) EnglishSkill skill,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(englishService.getSessions(page, size, skill, status));
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnglishSession> createSession(@RequestBody EnglishSession request) {
        return ApiResponse.success("Tạo phiên học thành công", englishService.createSession(request));
    }

    @PatchMapping("/sessions/{id}/complete")
    public ApiResponse<EnglishSession> completeSession(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Object> body
    ) {
        Integer durationSeconds = body != null && body.get("durationSeconds") != null
                ? ((Number) body.get("durationSeconds")).intValue() : null;
        Integer selfRating = body != null && body.get("selfRating") != null
                ? ((Number) body.get("selfRating")).intValue() : null;
        String difficulty = body != null ? (String) body.get("difficulty") : null;
        String outcomeNotes = body != null ? (String) body.get("outcomeNotes") : null;
        return ApiResponse.success("Hoàn thành phiên học", englishService.completeSession(id, durationSeconds, selfRating, difficulty, outcomeNotes));
    }

    // --- Vocabulary & Spaced Repetition ---
    @GetMapping("/vocabulary")
    public ApiResponse<PageResponse<EnglishVocabularyItem>> getVocabulary(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(englishService.getVocabulary(page, size, status, keyword));
    }

    @PostMapping("/vocabulary")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnglishVocabularyItem> createVocabulary(@RequestBody EnglishVocabularyItem request) {
        return ApiResponse.success("Thêm từ vựng thành công", englishService.createVocabulary(request));
    }

    @PostMapping("/vocabulary/ai-lookup")
    public ApiResponse<Map<String, Object>> lookupVocabulary(@RequestBody Map<String, String> body) {
        String term = body.getOrDefault("term", "").trim();
        return ApiResponse.success("Tra từ thành công", practiceReviewService.lookupVocabulary(term));
    }

    @PatchMapping("/vocabulary/{id}/archive")
    public ApiResponse<EnglishVocabularyItem> archiveVocabulary(@PathVariable UUID id) {
        return ApiResponse.success("Đã lưu trữ từ vựng", englishService.archiveVocabulary(id));
    }

    @PutMapping("/vocabulary/{id}")
    public ApiResponse<EnglishVocabularyItem> updateVocabulary(@PathVariable UUID id, @RequestBody EnglishVocabularyItem request) {
        return ApiResponse.success("Đã cập nhật từ vựng", englishService.updateVocabulary(id, request));
    }

    @DeleteMapping("/vocabulary/{id}")
    public ApiResponse<Void> deleteVocabulary(@PathVariable UUID id) {
        englishService.deleteVocabulary(id);
        return ApiResponse.success("Đã xóa từ vựng", null);
    }

    @GetMapping("/review/queue")
    public ApiResponse<List<EnglishVocabularyItem>> getReviewQueue(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.success(englishService.getReviewQueue(limit));
    }

    @PostMapping("/review/{vocabularyId}/answer")
    public ApiResponse<EnglishVocabularyItem> submitReviewAnswer(
            @PathVariable UUID vocabularyId,
            @RequestBody Map<String, String> body
    ) {
        String result = body.get("result");
        String reviewMode = body.get("reviewMode");
        return ApiResponse.success("Đã ghi nhận ôn tập", englishService.submitReviewAnswer(vocabularyId, result, reviewMode));
    }

    // --- Reading (Milestone 3) ---
    @GetMapping("/reading")
    public ApiResponse<List<EnglishReadingRecord>> getReadingRecords() {
        return ApiResponse.success(readingWritingService.getReadingRecords());
    }

    @PostMapping("/reading/analyze")
    public ApiResponse<EnglishReadingRecord> analyzeReading(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String sourceText = (String) body.get("sourceText");
        String readingPurpose = (String) body.get("readingPurpose");
        boolean runAi = body.get("runAi") == null || Boolean.TRUE.equals(body.get("runAi"));
        return ApiResponse.success("Đã lưu bài đọc", readingWritingService.saveAndAnalyzeReading(title, sourceText, readingPurpose, runAi));
    }

    // --- Writing & Error Bank (Milestone 4) ---
    @GetMapping("/writing")
    public ApiResponse<List<EnglishWritingRecord>> getWritingRecords() {
        return ApiResponse.success(readingWritingService.getWritingRecords());
    }

    @PostMapping("/writing/review")
    public ApiResponse<EnglishWritingRecord> reviewWriting(@RequestBody Map<String, Object> body) {
        String writingType = (String) body.get("writingType");
        String prompt = (String) body.get("prompt");
        String originalDraft = (String) body.get("originalDraft");
        boolean runAi = body.get("runAi") == null || Boolean.TRUE.equals(body.get("runAi"));
        return ApiResponse.success("Đã lưu bài viết", readingWritingService.saveAndReviewWriting(writingType, prompt, originalDraft, runAi));
    }

    @PostMapping("/writing/fix-sentence")
    public ApiResponse<Map<String, Object>> fixSentence(@RequestBody Map<String, String> body) {
        String sentence = body.getOrDefault("sentence", "").trim();
        String tone = body.getOrDefault("tone", "Natural");
        return ApiResponse.success("Sentence checked", practiceReviewService.fixSentence(sentence, tone));
    }

    @PostMapping("/writing/translate-vi-en")
    public ApiResponse<Map<String, Object>> translateViToEn(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "").trim();
        String tone = body.getOrDefault("tone", "Natural");
        return ApiResponse.success("Translated to English", practiceReviewService.translateViToEn(text, tone));
    }

    @GetMapping("/grammar/errors")
    public ApiResponse<List<EnglishGrammarError>> getGrammarErrors() {
        return ApiResponse.success(readingWritingService.getGrammarErrors());
    }

    @PostMapping("/grammar/errors")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EnglishGrammarError> addGrammarError(@RequestBody EnglishGrammarError req) {
        return ApiResponse.success("Đã lưu vào Error Bank", readingWritingService.addGrammarError(req));
    }

    @PatchMapping("/grammar/errors/{id}/status")
    public ApiResponse<EnglishGrammarError> updateErrorStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return ApiResponse.success("Đã cập nhật trạng thái", readingWritingService.updateErrorStatus(id, body.get("status")));
    }

    // --- Listening (Milestone 5) ---
    @GetMapping("/listening")
    public ApiResponse<List<EnglishListeningRecord>> getListeningRecords() {
        return ApiResponse.success(practiceReviewService.getListeningRecords());
    }

    @PostMapping("/listening/analyze")
    public ApiResponse<EnglishListeningRecord> analyzeListening(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String audioUrl = (String) body.get("audioUrl");
        String transcript = (String) body.get("transcript");
        String mode = (String) body.get("mode");
        boolean runAi = body.get("runAi") == null || Boolean.TRUE.equals(body.get("runAi"));
        return ApiResponse.success("Đã lưu bài nghe", practiceReviewService.saveAndAnalyzeListening(title, audioUrl, transcript, mode, runAi));
    }

    // --- Speaking (Milestone 6) ---
    @GetMapping("/speaking")
    public ApiResponse<List<EnglishSpeakingRecord>> getSpeakingRecords() {
        return ApiResponse.success(practiceReviewService.getSpeakingRecords());
    }

    @PostMapping("/speaking/feedback")
    public ApiResponse<EnglishSpeakingRecord> feedbackSpeaking(@RequestBody Map<String, Object> body) {
        String topic = (String) body.get("topic");
        String mode = (String) body.get("mode");
        String transcript = (String) body.get("transcript");
        Integer durationSeconds = body.get("durationSeconds") != null ? ((Number) body.get("durationSeconds")).intValue() : 0;
        Integer selfRating = body.get("selfRating") != null ? ((Number) body.get("selfRating")).intValue() : null;
        boolean runAi = body.get("runAi") == null || Boolean.TRUE.equals(body.get("runAi"));
        return ApiResponse.success("Đã lưu bài nói", practiceReviewService.saveAndFeedbackSpeaking(topic, mode, transcript, durationSeconds, selfRating, runAi));
    }

    // --- Weekly Review (Milestone 7) ---
    @GetMapping("/weekly-reviews")
    public ApiResponse<List<EnglishWeeklyReview>> getWeeklyReviews() {
        return ApiResponse.success(practiceReviewService.getWeeklyReviews());
    }

    @PostMapping("/weekly-reviews/generate")
    public ApiResponse<EnglishWeeklyReview> generateWeeklyReview(@RequestBody(required = false) Map<String, Object> body) {
        boolean runAi = body == null || body.get("runAi") == null || Boolean.TRUE.equals(body.get("runAi"));
        return ApiResponse.success("Đã tạo Weekly Review", practiceReviewService.generateWeeklyReview(runAi));
    }

    @PutMapping("/weekly-reviews/{id}")
    public ApiResponse<EnglishWeeklyReview> updateWeeklyReview(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return ApiResponse.success("Đã lưu Weekly Review", practiceReviewService.updateWeeklyReview(id, body.get("userEditedContent"), body.get("status")));
    }
}
