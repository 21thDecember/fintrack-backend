package com.personalfinance.english.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalfinance.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GeminiTextAIProvider implements TextAIProvider {

    private final ObjectMapper objectMapper;

    @Value("${GEMINI_API_KEY:}")
    private String apiKey;

    @Value("${english.ai.gemini.model:gemini-3.5-flash-lite}")
    private String model;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Override
    public String getProviderName() {
        return "GEMINI";
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    @Override
    public String generateJson(String systemInstruction, String userPrompt) {
        if (!isConfigured()) {
            throw new BusinessException("Chưa cấu hình GEMINI_API_KEY trên server. Vui lòng thêm biến môi trường GEMINI_API_KEY để sử dụng tính năng AI.");
        }

        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey.trim();

            Map<String, Object> body = Map.of(
                    "systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))),
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt)))),
                    "generationConfig", Map.of(
                            "responseMimeType", "application/json",
                            "temperature", 0.3
                    )
            );

            String requestBody = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Gemini API error status={}: {}", response.statusCode(), response.body());
                String detail = "";
                try {
                    JsonNode errNode = objectMapper.readTree(response.body()).path("error");
                    String msg = errNode.path("message").asText("");
                    if (!msg.isBlank()) detail = " — " + msg;
                } catch (Exception ignored) {}

                String prefix = switch (response.statusCode()) {
                    case 429 -> "Gemini AI đã vượt quá giới hạn lượt gọi (429 - Rate Limit/Quota)";
                    case 503 -> "Server Gemini AI đang quá tải tạm thời (503 - UNAVAILABLE)";
                    case 401, 403 -> "GEMINI_API_KEY không hợp lệ hoặc bị từ chối quyền truy cập (" + response.statusCode() + ")";
                    case 400 -> "Yêu cầu gửi tới Gemini AI không hợp lệ (400)";
                    default -> "Gemini AI trả về lỗi (" + response.statusCode() + ")";
                };
                throw new BusinessException(prefix + detail);
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isEmpty()) {
                throw new BusinessException("Gemini AI không trả về nội dung hợp lệ.");
            }

            return textNode.asText();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi gọi Gemini API", e);
            throw new BusinessException("Không thể kết nối tới Gemini AI: " + e.getMessage());
        }
    }
}
