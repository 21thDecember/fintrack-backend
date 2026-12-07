package com.personalfinance.english.presentation.controller;

import com.personalfinance.common.response.ApiResponse;
import com.personalfinance.common.response.PageResponse;
import com.personalfinance.english.application.service.EnglishService;
import com.personalfinance.english.domain.enums.EnglishSkill;
import com.personalfinance.english.domain.model.EnglishGoal;
import com.personalfinance.english.domain.model.EnglishResource;
import com.personalfinance.english.domain.model.EnglishSession;
import com.personalfinance.english.domain.model.EnglishVocabularyItem;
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

    @PatchMapping("/vocabulary/{id}/archive")
    public ApiResponse<EnglishVocabularyItem> archiveVocabulary(@PathVariable UUID id) {
        return ApiResponse.success("Đã lưu trữ từ vựng", englishService.archiveVocabulary(id));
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
}
