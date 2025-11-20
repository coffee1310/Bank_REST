package com.example.bank_rest.util.converter;

import com.example.bank_rest.dto.UserBehaviorProfile;
import com.example.bank_rest.entity.UserBehaviorProfileEntity;
import com.example.bank_rest.exception.UserDoesNotExistException;
import com.example.bank_rest.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class UserBehaviorProfileConverter implements EntityConverter<UserBehaviorProfileEntity, UserBehaviorProfile> {

    private final CardRepository cardRepository;

    @Override
    public UserBehaviorProfileEntity toEntity(UserBehaviorProfile dto) throws UserDoesNotExistException {
        UserBehaviorProfileEntity userBehaviorProfile = new UserBehaviorProfileEntity();
        userBehaviorProfile.builder()
                .card(cardRepository.getCardById(dto.getCardId()).get())
                .isHighRisk(dto.getIsHighRisk())
                .createdAt(LocalDateTime.now())
                .fraudRiskScore(dto.getFraudRiskScore())
                .avgTransferAmount(dto.getAverageAmount())
                .frequentRecipients(dto.getFrequentRecipients())
                .updatedAt(dto.getLastUpdated())
                .totalTransferredAmount(dto.getTotalTransferredAmount())
                .isHighRisk(dto.getIsHighRisk())
                .successfulTransfersCount(dto.getTotalTransactionsCount())
                .maxTransferAmount(dto.getMaxAmount())
                .build();

        return userBehaviorProfile;
    }

    @Override
    public UserBehaviorProfile toDto(UserBehaviorProfileEntity entity) throws UserDoesNotExistException {
        UserBehaviorProfile userBehaviorProfile = new UserBehaviorProfile(entity.getCard().getId());
        userBehaviorProfile.builder()
                .cardId(entity.getCard().getId())
                .averageAmount(entity.getAvgTransferAmount())
                .maxAmount(entity.getMaxTransferAmount())
                .dailyTransactionCount(entity.getTotalTransfersCount())
                .totalTransactionsCount(entity.getTotalTransfersCount())
                .totalTransferredAmount(entity.getTotalTransferredAmount())
                .fraudRiskScore(entity.getFraudRiskScore())
                .isHighRisk(entity.getIsHighRisk())
                .lastUpdated(entity.getUpdatedAt())
                .build();

        userBehaviorProfile.getFrequentRecipients().addAll(entity.getFrequentRecipients());

        for (Integer hour: entity.getPreferredTransferHours()) {
            userBehaviorProfile.getUsualTransactionTimes().add(LocalTime.of(hour, 0));
        }

        return userBehaviorProfile;
    }
}
