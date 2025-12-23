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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final UserBehaviorProfileService profileService;

    private static final BigDecimal LARGE_AMOUNT_THRESHOLD = BigDecimal.valueOf(100000);
    private static final BigDecimal DAILY_LIMIT = BigDecimal.valueOf(50000);
    private static final int HOURLY_TRANSACTION_LIMIT = 10;
    private static final int DAILY_TRANSACTION_LIMIT = 50;

    @Transactional
    public FraudRisk assessTransferRisk(TransferDTO transferDTO) {
        List<FraudIndicator> indicators = new ArrayList<>();
        int riskScore = 0;

        riskScore += checkAmountRisk(transferDTO, indicators);
        riskScore += checkFrequencyRisk(transferDTO, indicators);
        riskScore += checkTimeRisk(transferDTO, indicators);
        riskScore += checkBehaviorRisk(transferDTO, indicators);

        FraudRiskLevel level = determineRiskLevel(riskScore);
        String recommendation = generateRecommendation(level, indicators);

        // Обновляем профиль пользователя после оценки риска
        updateUserBehaviorProfile(transferDTO, indicators, riskScore);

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

        int dailyCount = getDailyTransactionCount(transfer.getCard_from_id());
        if (dailyCount >= DAILY_TRANSACTION_LIMIT) {
            indicators.add(FraudIndicator.DAILY_LIMIT_EXCEEDED);
            score += 25;
        }

        return score;
    }

    private int checkTimeRisk(TransferDTO transfer, List<FraudIndicator> indicators) {
        int score = 0;

        LocalTime transactionTime = LocalDateTime.now().toLocalTime();

        // Ночное время (1:00-5:00)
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

        // Сумма значительно превышает обычную
        if (profile.getAverageAmount().compareTo(BigDecimal.ZERO) > 0 &&
                transfer.getAmount().compareTo(profile.getAverageAmount().multiply(BigDecimal.valueOf(3))) > 0) {
            indicators.add(FraudIndicator.UNUSUAL_AMOUNT_PATTERN);
            score += 15;
        }

        // Новый получатель
        if (!profile.getFrequentRecipients().contains(transfer.getCard_to_id())) {
            indicators.add(FraudIndicator.NEW_RECIPIENT);
            score += 10;
        }

        // Необычное время для пользователя
        if (!profile.isUsualTransactionTime(LocalDateTime.now())) {
            indicators.add(FraudIndicator.UNUSUAL_TIME);
            score += 10;
        }

        return score;
    }

    private boolean isSuspiciousAmount(BigDecimal amount) {
        // Кратные 1000
        if (amount.remainder(BigDecimal.valueOf(1000)).compareTo(BigDecimal.ZERO) == 0) {
            return true;
        }

        // Суммы вида X.99
        BigDecimal fractional = amount.remainder(BigDecimal.ONE);
        return fractional.compareTo(BigDecimal.valueOf(0.99)) == 0;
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
        return transferRepository.getDailyTotalByCardId(cardId, LocalDateTime.now().toLocalDate())
                .orElse(BigDecimal.ZERO);
    }

    private int getLastHourTransactionCount(Long cardId) {
        return transferRepository.countTransactionsInLastHourByCard_id(cardId);
    }

    private int getDailyTransactionCount(Long cardId) {
        return transferRepository.countTransactionsTodayByCardId(cardId, LocalDateTime.now().toLocalDate());
    }

    private UserBehaviorProfile getUserBehaviorProfile(Long cardId) {
        return profileService.getProfile(cardId);
    }

    private void updateUserBehaviorProfile(TransferDTO transfer, List<FraudIndicator> indicators, int riskScore) {
        try {
            UserBehaviorProfile profile = profileService.getProfile(transfer.getCard_from_id());

            // Обновляем статистику
            profile.setTotalTransactionsCount(profile.getTotalTransactionsCount() + 1);
            profile.setDailyTransactionCount(profile.getDailyTransactionCount() + 1);

            // Обновляем суммы
            profile.setTotalTransferredAmount(
                    profile.getTotalTransferredAmount().add(transfer.getAmount())
            );

            // Пересчитываем среднюю сумму
            if (profile.getTotalTransactionsCount() > 0) {
                BigDecimal newAverage = profile.getTotalTransferredAmount()
                        .divide(BigDecimal.valueOf(profile.getTotalTransactionsCount()), 2, BigDecimal.ROUND_HALF_UP);
                profile.setAverageAmount(newAverage);
            }

            // Обновляем максимальную сумму
            if (transfer.getAmount().compareTo(profile.getMaxAmount()) > 0) {
                profile.setMaxAmount(transfer.getAmount());
            }

            // Добавляем получателя
            profile.getFrequentRecipients().add(transfer.getCard_to_id());

            // Добавляем время транзакции
            profile.getUsualTransactionTimes().add(
                    LocalDateTime.now().toLocalTime().withMinute(0).withSecond(0).withNano(0)
            );

            // Обновляем риск-профиль
            profile.setFraudRiskScore(riskScore);
            profile.setIsHighRisk(riskScore >= 40);
            profile.setLastUpdated(LocalDateTime.now());

            // Сохраняем обновленный профиль
            profileService.saveProfile(profile);

            log.debug("User behavior profile updated for card: {}", transfer.getCard_from_id());

        } catch (Exception e) {
            log.error("Error updating user behavior profile for card: {}", transfer.getCard_from_id(), e);
        }
    }
}