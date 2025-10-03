package com.example.bank_rest.event;

import org.springframework.context.ApplicationEvent;

import java.time.Clock;
import java.time.LocalDateTime;

public abstract class BankEvent extends ApplicationEvent {
    private final String eventId;
    private final LocalDateTime timestamp;

    public BankEvent(Object source) {
        super(source);
        this.eventId = java.util.UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }
}
