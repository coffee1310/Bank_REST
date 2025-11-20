package com.example.bank_rest.repository;

import com.example.bank_rest.dto.UserBehaviorProfile;
import com.example.bank_rest.entity.UserBehaviorProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserBehaviorProfileRepository extends JpaRepository<UserBehaviorProfileEntity, Long> {
    @Query("SELECT p FROM UserBehaviorProfileEntity p WHERE p.card.id = :cardId")
    Optional<UserBehaviorProfileEntity> findByCardId(@Param("cardId") Long cardId);

    @Query("SELECT COUNT(p) > 0 FROM UserBehaviorProfileEntity p WHERE p.card.id = :cardId")
    boolean existsByCardId(@Param("cardId") Long cardId);
}
