package com.bank.account.service;

import com.bank.account.exception.DuplicateAccountException;
import com.bank.account.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {

    private final AccountRepository accountRepository;
    private final AccountNumberSequenceRepository sequenceRepository;

    public AccountNumberGenerator(AccountRepository accountRepository,
                                  AccountNumberSequenceRepository sequenceRepository) {
        this.accountRepository = accountRepository;
        this.sequenceRepository = sequenceRepository;
    }
// account number generator
    @Transactional
    public String generate() {
        // get next long from sequence table
        long next = sequenceRepository.getNextVal();

        String accountNumber = String.valueOf(next);

        // extra guard (should not happen if sequence is consistent)
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new DuplicateAccountException("Generated accountNumber already exists: " + accountNumber);
        }
        return accountNumber;
    }
}
