package com.personalfinance.common.controller;

import com.personalfinance.common.response.ApiResponse;
import com.personalfinance.common.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Controller kiểm tra trạng thái hoạt động (Health check / Ping)
 * Dùng cho các dịch vụ giám sát (UptimeRobot, Cron-job.org) để giữ server không bị sleep trên Render
 */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class HealthController {

    private final RedisService redisService;

    @GetMapping({"/api/health", "/api/ping", "/health"})
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        boolean redisConnected = redisService.ping();
        Map<String, Object> status = Map.of(
                "status", "UP",
                "service", "fintrack-backend",
                "redis", redisConnected ? "UP" : "DOWN",
                "timestamp", OffsetDateTime.now()
        );
        return ResponseEntity.ok(ApiResponse.success("FinTrack backend is healthy", status));
    }

    @GetMapping("/api/health/redis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testRedis() {
        boolean ping = redisService.ping();
        String testKey = "fintrack:test:health";
        redisService.set(testKey, "upstash-redis-ok", 60, TimeUnit.SECONDS);
        Object val = redisService.get(testKey);
        boolean writeReadOk = "upstash-redis-ok".equals(val);
        redisService.delete(testKey);

        Map<String, Object> result = new HashMap<>();
        result.put("connected", ping);
        result.put("readWriteSuccess", writeReadOk);
        result.put("provider", "Upstash Redis");
        result.put("timestamp", OffsetDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Kiểm tra kết nối Upstash Redis thành công", result));
    }
}
