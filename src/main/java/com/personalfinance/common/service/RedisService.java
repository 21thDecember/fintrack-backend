package com.personalfinance.common.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Tiện ích Service thao tác với Redis (Key-Value, Caching, Token Blacklist, v.v.)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Lưu giá trị không giới hạn thời gian
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("Lỗi khi lưu Redis key {}: {}", key, e.getMessage());
        }
    }

    /**
     * Lưu giá trị có thời hạn timeout theo TimeUnit
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.error("Lỗi khi lưu Redis key {} với thời hạn: {}", key, e.getMessage());
        }
    }

    /**
     * Lưu giá trị có thời hạn Duration
     */
    public void set(String key, Object value, Duration duration) {
        try {
            redisTemplate.opsForValue().set(key, value, duration);
        } catch (Exception e) {
            log.error("Lỗi khi lưu Redis key {} với Duration: {}", key, e.getMessage());
        }
    }

    /**
     * Lấy giá trị theo key
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Lỗi khi đọc Redis key {}: {}", key, e.getMessage());
            return null;
        }
    }

    /**
     * Lấy giá trị và ép kiểu theo Class
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                return (T) value;
            }
            return null;
        } catch (Exception e) {
            log.error("Lỗi khi đọc ép kiểu Redis key {}: {}", key, e.getMessage());
            return null;
        }
    }

    /**
     * Xóa 1 key
     */
    public Boolean delete(String key) {
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            log.error("Lỗi khi xóa Redis key {}: {}", key, e.getMessage());
            return false;
        }
    }

    /**
     * Xóa danh sách keys
     */
    public Long delete(Collection<String> keys) {
        try {
            return redisTemplate.delete(keys);
        } catch (Exception e) {
            log.error("Lỗi khi xóa danh sách Redis keys: {}", e.getMessage());
            return 0L;
        }
    }

    /**
     * Xóa các keys theo tiền tố prefix*
     */
    public void deleteByPrefix(String prefix) {
        try {
            Set<String> keys = stringRedisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.error("Lỗi khi xóa Redis keys theo prefix {}: {}", prefix, e.getMessage());
        }
    }

    /**
     * Kiểm tra key có tồn tại không
     */
    public boolean hasKey(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra tồn tại Redis key {}: {}", key, e.getMessage());
            return false;
        }
    }

    /**
     * Đặt thời gian hết hạn cho key
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Lỗi khi đặt expire cho Redis key {}: {}", key, e.getMessage());
            return false;
        }
    }

    /**
     * Lấy thời gian còn lại của key (giây)
     */
    public Long getExpire(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Lỗi khi lấy thời gian expire Redis key {}: {}", key, e.getMessage());
            return -1L;
        }
    }

    /**
     * Kiểm tra kết nối Redis (PING - PONG)
     */
    public boolean ping() {
        try {
            String pong = stringRedisTemplate.execute((org.springframework.data.redis.core.RedisCallback<String>) connection -> connection.ping());
            return "PONG".equalsIgnoreCase(pong);
        } catch (Exception e) {
            log.error("Kiểm tra kết nối Redis thất bại chi tiết:", e);
            return false;
        }
    }
}
