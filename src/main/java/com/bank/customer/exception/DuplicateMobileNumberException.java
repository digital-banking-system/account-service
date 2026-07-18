package com.bank.customer.exception;

public class DuplicateMobileNumberException extends RuntimeException {
    public DuplicateMobileNumberException(String mobileNumber) {
        super("Duplicate mobile number: " + mobileNumber);
    }
}