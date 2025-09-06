package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.config.BookingProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RateLimitingService {

    private final StringRedisTemplate stringRedisTemplate;
    private final BookingProperties bookingProperties;

    public boolean allowRequest(String clientIp) {
        if (!isRedisAvailable()) {
            return true;
        }

        long currentSecond = Instant.now().getEpochSecond();
        String key = "rate_limit:" + clientIp + ":" + currentSecond;

        try {
            Long count = stringRedisTemplate.opsForValue().increment(key);
            if (count != null && count == 1L) {
                stringRedisTemplate.expire(key, 1, TimeUnit.SECONDS);
            }

            return count != null && count <= bookingProperties.getRateLimitingRequestsPerSecond();

        } catch (Exception e) {
            return false;
        }
    }

    private boolean isRedisAvailable() {
        try {
            stringRedisTemplate.getConnectionFactory().getConnection().ping();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}