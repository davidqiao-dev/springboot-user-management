package com.qiao.usermanagement.service;

import com.qiao.usermanagement.cache.CachedUser;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class UserCacheServiceImpl implements UserCacheService {

    private static final String CACHE_PREFIX = "users:";

    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    private final RedisTemplate<String, CachedUser> redisTemplate;

    public UserCacheServiceImpl(RedisTemplate<String, CachedUser> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<CachedUser> get(Long id) {
        CachedUser cachedUser = redisTemplate
                .opsForValue()
                .get(CACHE_PREFIX + id);

        return Optional.ofNullable(cachedUser);
    }

    @Override
    public void put(CachedUser cachedUser) {
        redisTemplate
                .opsForValue()
                .set(
                        CACHE_PREFIX + cachedUser.id(),
                        cachedUser,
                        CACHE_TTL
                );
    }

    @Override
    public void evict(Long id) {

        redisTemplate.delete(CACHE_PREFIX + id);
    }
}
