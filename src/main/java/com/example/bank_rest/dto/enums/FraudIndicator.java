package com.example.bank_rest.dto.enums;

public enum FraudIndicator {
    LARGE_AMOUNT,              // Сумма > 100,000
    SUSPICIOUS_AMOUNT,         // Подозрительная сумма (кратная 1000 или 99.99)
    DAILY_LIMIT_EXCEEDED,      // Превышен дневной лимит
    HIGH_FREQUENCY,            // Слишком много операций за час
    UNUSUAL_TIME,              // Операция ночью (1:00-5:00)
    DIFFERENT_COUNTRY,         // Операция из другой страны
    UNUSUAL_AMOUNT_PATTERN,    // Сумма сильно отличается от привычной
    NEW_RECIPIENT,             // Новый получатель
    MULTIPLE_SMALL_TRANSFERS   // Много мелких переводов подряд
}
