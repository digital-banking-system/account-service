package com.bank.account.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        @NotBlank(message = "accountType is required")
        String accountType,

        @DecimalMin(value = "0.00", inclusive = true, message = "balance cannot be negative")
        BigDecimal balance,

        @NotBlank(message = "branchCode is required")
        String branchCode,

        String customerId,
        @NotBlank(message = "currency is required")
        String currency
) { }
