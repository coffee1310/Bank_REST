package com.example.bank_rest.service;


import com.example.bank_rest.dto.FraudRisk;
import com.example.bank_rest.dto.TransferDTO;
import com.example.bank_rest.dto.UserBehaviorProfile;
import com.example.bank_rest.dto.enums.FraudIndicator;
import com.example.bank_rest.dto.enums.FraudRiskLevel;
import com.example.bank_rest.repository.CardRepository;
import com.example.bank_rest.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudDetectionService {

    private final TransferRepository transferRepository;
    private final CardRepository cardRepository;

    private static final BigDecimal LARGE_AMOUNT_THRESHOLD = BigDecimal.valueOf(100000);
    private static final BigDecimal DAILY_LIMIT = BigDecimal.valueOf(50000);
    private static final int HOURLY_TRANSACTION_LIMIT = 10;
    private static final int DAILY_TRANSACTION_LIMIT = 50;

    public FraudRisk assessTransferRisk(TransferDTO transferDTO) {
        List<FraudIndicator> indicators = new ArrayList<>();
        int riskScore = 0;

        riskScore += checkAmountRisk(transferDTO, indicators);
        riskScore += checkFrequencyRisk(transferDTO, indicators);
        riskScore += checkTimeRisk(transferDTO, indicators);
        riskScore += checkBehaviorRisk(transferDTO, indicators);

        FraudRiskLevel level = determineRiskLevel(riskScore);
        String recommendation = generateRecommendation(level, indicators);

        return FraudRisk.builder()
                .riskLevel(level)
                .riskScore(riskScore)
                .indicators(indicators)
                .isHighRisk(level == FraudRiskLevel.HIGH)
                .recommendation(recommendation)
                .build();
    }

    private int checkAmountRisk(TransferDTO transfer, List<FraudIndicator> indicators) {
        int score = 0;

        if (transfer.getAmount().compareTo(LARGE_AMOUNT_THRESHOLD) > 0) {
            indicators.add(FraudIndicator.LARGE_AMOUNT);
            score += 30;
            log.warn("Large amount detected: {} for card {}",
                    transfer.getAmount(), transfer.getCard_from_id());
        }

        if (isSuspiciousAmount(transfer.getAmount())) {
            indicators.add(FraudIndicator.SUSPICIOUS_AMOUNT);
            score += 20;
        }

        BigDecimal dailyTotal = getDailyTotalForCard(transfer.getCard_from_id());
        if (dailyTotal.add(transfer.getAmount()).compareTo(DAILY_LIMIT) > 0) {
            indicators.add(FraudIndicator.DAILY_LIMIT_EXCEEDED);
            score += 25;
        }

        return score;
    }

    private int checkFrequencyRisk(TransferDTO transfer, List<FraudIndicator> indicators) {
        int score = 0;

        int lastHourCount = getLastHourTransactionCount(transfer.getCard_from_id());
        if (lastHourCount >= HOURLY_TRANSACTION_LIMIT) {
            indicators.add(FraudIndicator.HIGH_FREQUENCY);
            score += 20;
            log.warn("High frequency detected: {} transactions in last hour for card {}",
                    lastHourCount, transfer.getCard_from_id());
        }

        return score;
    }

    private int checkTimeRisk(TransferDTO transfer, List<FraudIndicator> indicators) {
        int score = 0;

        LocalTime transactionTime = LocalDateTime.now().toLocalTime();

        if (transactionTime.isAfter(LocalTime.of(1, 0)) &&
                transactionTime.isBefore(LocalTime.of(5, 0))) {
            indicators.add(FraudIndicator.UNUSUAL_TIME);
            score += 15;
            log.info("Unusual time transaction: {}", transactionTime);
        }

        return score;
    }

    private int checkBehaviorRisk(TransferDTO transfer, List<FraudIndicator> indicators) {
        int score = 0;

        UserBehaviorProfile profile = getUserBehaviorProfile(transfer.getCard_from_id());

        if (transfer.getAmount().compareTo(profile.getAverageAmount().multiply(BigDecimal.valueOf(3))) > 0) {
            indicators.add(FraudIndicator.UNUSUAL_AMOUNT_PATTERN);
            score += 15;
        }

        if (!profile.getFrequentRecipients().contains(transfer.getCard_to_id())) {
            indicators.add(FraudIndicator.NEW_RECIPIENT);
            score += 10;
        }

        if (!profile.isUsualTransactionTime(LocalDateTime.now())) {
            indicators.add(FraudIndicator.UNUSUAL_TIME);
            score += 10;
        }

        return score;
    }

    private boolean isSuspiciousAmount(BigDecimal amount) {
        if (amount.remainder(BigDecimal.valueOf(1000)).compareTo(BigDecimal.ZERO) == 0) {
            return true;
        }

        if (amount.remainder(BigDecimal.valueOf(100)).compareTo(BigDecimal.valueOf(99)) == 0) {
            return true;
        }

        return false;
    }

    private FraudRiskLevel determineRiskLevel(int score) {
        if (score >= 70) return FraudRiskLevel.HIGH;
        if (score >= 40) return FraudRiskLevel.MEDIUM;
        if (score >= 20) return FraudRiskLevel.LOW;
        return FraudRiskLevel.NONE;
    }

    private String generateRecommendation(FraudRiskLevel level, List<FraudIndicator> indicators) {
        switch (level) {
            case HIGH:
                return "БЛОКИРОВКА: Требуется срочная верификация оператором. Индикаторы: " + indicators;
            case MEDIUM:
                return "ПРЕДУПРЕЖДЕНИЕ: Запросить подтверждение по SMS. Индикаторы: " + indicators;
            case LOW:
                return "ВНИМАНИЕ: Мониторинг транзакции. Индикаторы: " + indicators;
            default:
                return "ОК: Транзакция безопасна";
        }
    }

    private BigDecimal getDailyTotalForCard(Long cardId) {
        return BigDecimal.valueOf(15000);
    }

    private int getLastHourTransactionCount(Long cardId) {
        return transferRepository.countTransactionsInLastHourByCard_id(cardId);
    }


    private UserBehaviorProfile getUserBehaviorProfile(Long cardId) {
        // Заглушка - в реальности можно кэшировать этот профиль
        UserBehaviorProfile profile = new UserBehaviorProfile();
        profile.getFrequentRecipients().add(123L); // Пример частого получателя
        profile.getFrequentRecipients().add(456L);
        return profile;
    }
}