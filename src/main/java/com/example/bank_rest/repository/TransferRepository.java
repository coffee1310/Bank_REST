package com.example.bank_rest.repository;

import com.example.bank_rest.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("SELECT COUNT(t) FROM Transfer t WHERE t.card_from.id = :cardId AND t.created_at >= :startTime")
    int countTransactionsInLastHourByCard_id(@Param("cardId") Long cardId, @Param("startTime") LocalDateTime startTime);

    default int countTransactionsInLastHourByCard_id(Long cardId) {
        return countTransactionsInLastHourByCard_id(cardId, LocalDateTime.now().minusHours(1));
    }

    @Query("SELECT COUNT(t) FROM Transfer t WHERE t.card_from.id = :cardId AND DATE(t.created_at) = :date")
    int countTransactionsTodayByCardId(@Param("cardId") Long cardId, @Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transfer t WHERE t.card_from.id = :cardId AND DATE(t.created_at) = :date")
    Optional<BigDecimal> getDailyTotalByCardId(@Param("cardId") Long cardId, @Param("date") LocalDate date);
}
