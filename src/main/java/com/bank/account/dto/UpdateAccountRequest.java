package com.bank.account.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record UpdateAccountRequest(
        String accountType,

        @DecimalMin(value = "0.00", inclusive = true, message = "balance cannot be negative")
        BigDecimal balance,

        String branchCode,

        String customerId,
        String currency
) { }
