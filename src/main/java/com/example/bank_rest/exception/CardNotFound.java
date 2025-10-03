package com.example.bank_rest.exception;

public class CardNotFound extends RuntimeException {

    public CardNotFound(String msg) {
        super(msg);
    }
}
