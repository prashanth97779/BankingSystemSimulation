package com.bankingsim.exception;

public class InvalidLoginException extends BankingException {
    public InvalidLoginException(String message) {
        super(message);
    }
}
