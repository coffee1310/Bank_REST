package com.example.bank_rest.repository.redis;

import com.example.bank_rest.dto.UserBehaviorProfile;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserBehaviorProfileRedisRepository {

    private static final String KEY = "UserBehaviorProfiles";
    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, UserBehaviorProfile> hashOperations;

    @PostConstruct
    private void init() {
        hashOperations = redisTemplate.opsForHash();
    }

    public Optional<UserBehaviorProfile> findByCardId(Long cardId) {
        return Optional.ofNullable(hashOperations.get(KEY, cardId.toString()));
    }

    public void add(final UserBehaviorProfile userBehaviorProfile) {
        hashOperations.put(KEY, userBehaviorProfile.getCardId().toString(), userBehaviorProfile);
    }

    public boolean existsByCardId(Long cardId) {
        return hashOperations.hasKey(KEY, cardId.toString());
    }

    public long count() {
        return hashOperations.size(KEY);
    }

    public void clearAll() {
        hashOperations.delete(KEY);
    }

}
