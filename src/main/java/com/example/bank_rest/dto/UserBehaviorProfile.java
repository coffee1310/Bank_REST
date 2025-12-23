package com.example.bank_rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBehaviorProfile {

    private Long cardId;
    private BigDecimal averageAmount = BigDecimal.valueOf(5000);
    private BigDecimal maxAmount = BigDecimal.valueOf(50000);

    @JsonSerialize(contentUsing = LocalTimeSerializer.class)
    @JsonDeserialize(contentUsing = LocalTimeDeserializer.class)
    private Set<LocalTime> usualTransactionTimes = new HashSet<>();
    private Set<Long> frequentRecipients = new HashSet<>();
    private Integer dailyTransactionCount = 0;
    private Integer totalTransactionsCount = 0;
    private BigDecimal totalTransferredAmount = BigDecimal.ZERO;
    private Integer fraudRiskScore = 0;
    private Boolean isHighRisk = false;

    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastUpdated;

    public UserBehaviorProfile(Long cardId) {
        this.cardId = cardId;
        for (int hour = 9; hour < 20; hour++) {
            usualTransactionTimes.add(LocalTime.of(hour, 0));
        }
    }

    public boolean isUsualTransactionTime(LocalDateTime time) {
        return usualTransactionTimes.contains(time.toLocalTime());
    }
}
