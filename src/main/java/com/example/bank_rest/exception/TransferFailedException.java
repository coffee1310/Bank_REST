package com.example.bank_rest.exception;

public class TransferFailedException extends RuntimeException {
    public TransferFailedException(String msg) {
        super(msg);
    }
}
