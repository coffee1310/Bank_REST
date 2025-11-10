package com.example.bank_rest.repository.redis;

import com.example.bank_rest.dto.UserBehaviorProfile;

import java.util.Map;

public interface IRedisRepository {
    Map<Object, Object> findUserBehaviorProfile();
    void add(UserBehaviorProfile userBehaviorProfile);
    void delete(String id);
    UserBehaviorProfile findMovie(String id);
}
