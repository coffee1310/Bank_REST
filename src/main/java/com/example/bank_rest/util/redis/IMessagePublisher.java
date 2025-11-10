package com.example.bank_rest.util.redis;

public interface IMessagePublisher {
    void publish(final String message);
}
