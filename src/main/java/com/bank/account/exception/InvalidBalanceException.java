package com.bank.account.exception;
import java.math.BigDecimal;

public class InvalidBalanceException extends RuntimeException {
    public InvalidBalanceException(BigDecimal balance) {
        super("Invalid balance: " + balance);
    }
}

