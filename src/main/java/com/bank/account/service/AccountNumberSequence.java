package com.bank.account.service;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity(name = "account_number_sequence")
public class AccountNumberSequence {

    @Id
    private String name;

    private long nextVal;

    protected AccountNumberSequence() {}

    public AccountNumberSequence(String name, long nextVal) {
        this.name = name;
        this.nextVal = nextVal;
    }

    public String getName() { return name; }
    public long getNextVal() { return nextVal; }
    public void setNextVal(long nextVal) { this.nextVal = nextVal; }
}
