package com.bank.customer.service;

import com.bank.customer.dto.CustomerCreateRequest;
import com.bank.customer.dto.CustomerUpdateRequest;
import com.bank.customer.response.CustomerResponse;

import java.util.List;
import java.util.UUID;

public interface CustomerService {
    CustomerResponse create(CustomerCreateRequest request, String email);
    CustomerResponse getByCustomerId(String customerId, String email);
    CustomerResponse getById(UUID id, String email);
    List<CustomerResponse> getAll(String email);
    CustomerResponse update(UUID id, CustomerUpdateRequest request, String email);
    String delete(UUID id, String email);
}

