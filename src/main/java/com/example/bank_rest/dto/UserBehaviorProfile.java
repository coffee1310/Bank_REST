package com.example.bank_rest.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class UserBehaviorProfile {

    private BigDecimal averageAmount = BigDecimal.valueOf(5000);
    private BigDecimal maxAmount = BigDecimal.valueOf(50000);
    private Set<LocalTime> usualTransactionTimes = new HashSet<>();
    private Set<Long> frequentRecipients = new HashSet<>();
    private int dailyTransactionCount = 0;

    public UserBehaviorProfile() {
        for (int hour = 9; hour < 20; hour++) {
            usualTransactionTimes.add(LocalTime.of(hour, 0));
        }
    }

    public boolean isUsualTransactionTime(java.time.LocalDateTime time) {
        return usualTransactionTimes.contains(time.toLocalTime());
    }
}
