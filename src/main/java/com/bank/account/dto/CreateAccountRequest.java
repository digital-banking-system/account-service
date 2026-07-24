package com.bank.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank(message = "accountType is required")
        String accountType,

        @DecimalMin(value = "0.00", inclusive = false, message = "balance must be positive")
        BigDecimal balance,

        @NotBlank(message = "branchCode is required")
        String branchCode,

        // Optional; if omitted we default to INR / ACTIVE
        String currency
) { }
