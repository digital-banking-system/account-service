// account-service/src/main/java/com/example/account/response/AccountResponse.java
package com.bank.account.response;

import com.bank.account.entity.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountNumber,
        String customerId,
        String accountType,
        BigDecimal balance,
        String currency,
        String branchCode,
        String email,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) { }
