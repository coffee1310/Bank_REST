package com.example.bank_rest.exception;

public class TransferNotFound extends RuntimeException {
    public TransferNotFound(String message) {
        super(message);
    }
}
