package com.bank.account.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResponse {
    private UUID id;              // if CustomerResponse.id is UUID in customer-service
    private String customerId;
    // getters/setters (include only fields you need; customerId at minimum)
}
