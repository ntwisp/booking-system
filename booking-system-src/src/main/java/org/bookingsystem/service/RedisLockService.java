package org.bookingsystem.service;

import lombok.RequiredArgsConstructor;
import org.bookingsystem.config.BookingProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisLockService {

    private final StringRedisTemplate stringRedisTemplate;
    private final BookingProperties bookingProperties;

    public boolean acquireLock(String key) {
        String lockKey = "lock:" + key;
        String value = UUID.randomUUID().toString();

        return Boolean.TRUE.equals(stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, value, bookingProperties.getLockTimeoutMs(), TimeUnit.MILLISECONDS));
    }

    public void releaseLock(String key) {
        stringRedisTemplate.delete("lock:" + key);
    }
}