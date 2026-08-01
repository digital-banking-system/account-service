package com.bank.account.service;

import com.bank.account.client.CustomerClient;
import com.bank.account.client.CustomerResponse;
import com.bank.account.config.JwtCustomerIdExtractor;
import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.dto.UpdateAccountRequest;
import com.bank.account.entity.Account;
import com.bank.account.entity.AccountStatus;
import com.bank.account.exception.AccountNotFoundException;
import com.bank.account.exception.CustomerNotFoundException;
import com.bank.account.exception.DuplicateAccountException;
import com.bank.account.exception.InvalidBalanceException;
import com.bank.account.repository.AccountRepository;
import com.bank.account.response.AccountResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final CustomerClient customerClient;
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final JwtCustomerIdExtractor jwtCustomerIdExtractor;

    @Value("${account.defaults.currency:INR}")
    private String defaultCurrency;

    @Value("${account.defaults.status:ACTIVE}")
    private String defaultStatus;

    public AccountService(CustomerClient customerClient,
                          AccountRepository accountRepository,
                          AccountNumberGenerator accountNumberGenerator,
                          JwtCustomerIdExtractor jwtCustomerIdExtractor) {

        this.customerClient = customerClient;
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
        this.jwtCustomerIdExtractor = jwtCustomerIdExtractor;
    }

    // ================= CREATE ACCOUNT =================

    public AccountResponse create(CreateAccountRequest req) {

        String email = jwtCustomerIdExtractor.getEmail();

        if (email == null || email.isBlank()) {
            throw new RuntimeException("Authenticated Email missing");
        }

        CustomerResponse customer =
                customerClient.getByEmail(email).getData();

        if (customer == null || customer.getCustomerId() == null) {
            throw new CustomerNotFoundException(email);
        }

        if (req.balance() == null || req.balance().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidBalanceException(req.balance());
        }

        String accountNumber = accountNumberGenerator.generate();

        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new DuplicateAccountException(
                    "Account number already exists : " + accountNumber);
        }

        String currency =
                req.currency() == null || req.currency().isBlank()
                        ? defaultCurrency
                        : req.currency();

        LocalDateTime now = LocalDateTime.now();

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .customerId(customer.getCustomerId())
                .email(email)
                .accountType(req.accountType())
                .balance(req.balance())
                .currency(currency)
                .branchCode(req.branchCode())
                .status(AccountStatus.valueOf(defaultStatus))
                .createdAt(now)
                .updatedAt(now)
                .build();

        Account saved = accountRepository.save(account);

        return toResponse(saved);
    }

    // ================= GET BY UUID =================

    public AccountResponse getById(UUID id, String email) {

        Account account = accountRepository.findById(id)
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new AccountNotFoundException(id));

        return toResponse(account);
    }

    // ================= GET BY CUSTOMER =================

    public AccountResponse getByCustomer(String customerId,
                                         String email) {

        Account account = accountRepository.findByCustomerId(customerId)
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        return toResponse(account);
    }

    // ================= GET BY ACCOUNT NUMBER =================

    public AccountResponse getByAccountNumber(String accountNumber,
                                              String email) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                UUID.nameUUIDFromBytes(accountNumber.getBytes())
                        ));

        return toResponse(account);
    }

    // ================= GET ALL =================

    public List<AccountResponse> getAll(String email) {

        return accountRepository.findAll()
                .stream()
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .map(this::toResponse)
                .toList();
    }

    // ================= UPDATE =================

    public AccountResponse update(UUID id,
                                  UpdateAccountRequest req,
                                  String email) {

        Account account = accountRepository.findById(id)
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new AccountNotFoundException(id));

        if (req.balance() == null ||
                req.balance().compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidBalanceException(req.balance());
        }

        if (req.accountType() != null) {
            account.setAccountType(req.accountType());
        }

        if (req.balance() != null) {
            account.setBalance(req.balance());
        }

        if (req.currency() != null) {
            account.setCurrency(req.currency());
        }

        if (req.branchCode() != null) {
            account.setBranchCode(req.branchCode());
        }

        account.setUpdatedAt(LocalDateTime.now());

        Account updated = accountRepository.save(account);

        return toResponse(updated);
    }

    // ================= DELETE =================

    public void delete(UUID id,
                       String email) {

        Account account = accountRepository.findById(id)
                .filter(acc -> acc.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new AccountNotFoundException(id));

        accountRepository.delete(account);
    }
    // ================= INTERNAL =================

    public AccountResponse getByAccountNumberInternal(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                UUID.nameUUIDFromBytes(accountNumber.getBytes())
                        ));

        return toResponse(account);
    }
    public AccountResponse internalUpdate(UUID id,
                                  UpdateAccountRequest req) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));

        if (req.balance() == null ||
                req.balance().compareTo(BigDecimal.ZERO) < 0) {

            throw new InvalidBalanceException(req.balance());
        }

//        account.setAccountType(req.accountType());
//        account.setBalance(req.balance());
//        account.setCurrency(req.currency());
//        account.setBranchCode(req.branchCode());
        if (req.accountType() != null) {
            account.setAccountType(req.accountType());
        }

        if (req.balance() != null) {
            account.setBalance(req.balance());
        }

        if (req.currency() != null) {
            account.setCurrency(req.currency());
        }

        if (req.branchCode() != null) {
            account.setBranchCode(req.branchCode());
        }
        account.setUpdatedAt(LocalDateTime.now());


        Account updated = accountRepository.save(account);

        return toResponse(updated);
    }

    // ================= MAPPER =================

    private AccountResponse toResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerId(),
                account.getAccountType(),
                account.getBalance(),
                account.getCurrency(),
                account.getBranchCode(),
                account.getEmail(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}