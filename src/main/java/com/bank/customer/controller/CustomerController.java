package com.bank.customer.controller;

import com.bank.customer.dto.CustomerCreateRequest;
import com.bank.customer.dto.CustomerUpdateRequest;
import com.bank.customer.response.ApiResponse;
import com.bank.customer.response.CustomerResponse;
import com.bank.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CustomerResponse> create(@Valid @RequestBody CustomerCreateRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        CustomerResponse created = customerService.create(request, email);
        return ApiResponse.<CustomerResponse>builder()
                .message("Customer created successfully")
                .data(created)
                .build();
    }

    @GetMapping("/by/{customerId}")
    public ApiResponse<CustomerResponse> getByCustomerId(@PathVariable String customerId,
                                                         @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        CustomerResponse c = customerService.getByCustomerId(customerId, email);
        return ApiResponse.<CustomerResponse>builder()
                .message("Customer fetched successfully")
                .data(c)
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> getById(@PathVariable UUID id,
                                                 @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        CustomerResponse c = customerService.getById(id, email);
        return ApiResponse.<CustomerResponse>builder()
                .message("Customer fetched successfully")
                .data(c)
                .build();
    }

    @GetMapping
    public ApiResponse<List<CustomerResponse>> getAll(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        List<CustomerResponse> list = customerService.getAll(email);
        return ApiResponse.<List<CustomerResponse>>builder()
                .message("Customers fetched successfully")
                .data(list)
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable UUID id,
                                                @Valid @RequestBody CustomerUpdateRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        CustomerResponse updated = customerService.update(id, request, email);
        return ApiResponse.<CustomerResponse>builder()
                .message("Customer updated successfully")
                .data(updated)
                .build();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<String> delete(@PathVariable UUID id,
                                      @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        String message = customerService.delete(id, email);
        return ApiResponse.<String>builder()
                .message(message)
                .data(null)
                .build();
    }


}
