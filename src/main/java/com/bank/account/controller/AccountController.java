package com.bank.account.controller;

import com.bank.account.dto.CreateAccountRequest;
import com.bank.account.dto.UpdateAccountRequest;
import com.bank.account.response.AccountResponse;
import com.bank.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/create")
    public AccountResponse create(@Valid @RequestBody CreateAccountRequest req) {
        return accountService.create(req);
    }

    @GetMapping("/id/{uuid}")
    public AccountResponse getById(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        return accountService.getById(uuid, email);
    }

    @GetMapping("/customer/{customerId}")
    public AccountResponse getByCustomer(
            @PathVariable String customerId,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        return accountService.getByCustomer(customerId, email);
    }

    @GetMapping("/number/{accountNumber}")
    public AccountResponse getByAccountNumber(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        return accountService.getByAccountNumber(accountNumber, email);
    }

    @GetMapping("/all")
    public List<AccountResponse> getAll(
            @AuthenticationPrincipal Jwt jwt) {
String email = jwt.getClaimAsString("email");
        return accountService.getAll(email);
    }

    @PutMapping("/update/{uuid}")
    public AccountResponse update(
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateAccountRequest req,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        return accountService.update(uuid, req, email);
    }

    @DeleteMapping("/delete/{uuid}")
    public void delete(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getClaimAsString("email");
        accountService.delete(uuid, email);
    }
    @GetMapping("/internal/get/{accountNumber}")
    public AccountResponse getByAccountNumberInternal(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal Jwt jwt) {

        // Token is already validated by Spring Security.
        // We don't verify ownership here.
        return accountService.getByAccountNumberInternal(accountNumber);
    }

    @PutMapping("/internal/update/{uuid}")
    public AccountResponse internalUpdate(
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateAccountRequest req,
            @AuthenticationPrincipal Jwt jwt) {

        return accountService.internalUpdate(uuid, req);
    }
}