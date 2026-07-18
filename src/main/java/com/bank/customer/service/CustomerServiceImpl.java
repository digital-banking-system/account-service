package com.bank.customer.service;

import com.bank.customer.dto.CustomerCreateRequest;
import com.bank.customer.dto.CustomerUpdateRequest;
import com.bank.customer.entity.Customer;
import com.bank.customer.exception.CustomerNotFoundException;
import com.bank.customer.exception.DuplicateEmailException;
import com.bank.customer.exception.DuplicateMobileNumberException;
import com.bank.customer.repository.CustomerRepository;
import com.bank.customer.response.CustomerResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse create(CustomerCreateRequest request, String email) {
        if (!request.getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException("Email in request does not match authenticated user");
        }
        if (customerRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(request.getEmail());
        }
        if (customerRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new DuplicateMobileNumberException(request.getMobileNumber());
        }

        Customer saved = customerRepository.save(
                Customer.builder()
                        .customerId(request.getCustomerId())
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .email(request.getEmail())
                        .mobileNumber(request.getMobileNumber())
                        .dateOfBirth(request.getDateOfBirth())
                        .gender(request.getGender())
                        .address(request.getAddress())
                        .city(request.getCity())
                        .state(request.getState())
                        .country(request.getCountry())
                        .postalCode(request.getPostalCode())
                        .status(request.getStatus())
                        .createdAt(LocalDateTime.now())
//                        .updatedAt(LocalDateTime.now())
                        .build()
        );

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getByCustomerId(String customerId, String email) {
        Customer c = customerRepository.findByCustomerId(customerId)
                .filter(customer -> customer.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        return toResponse(c);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getById(UUID id, String email) {
        Customer c = customerRepository.findById(id)
                .filter(customer -> customer.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return toResponse(c);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll(String email) {
        return customerRepository.findAll().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CustomerResponse update(UUID id, CustomerUpdateRequest request, String email) {
        Customer existing = customerRepository.findById(id)
                .filter(customer -> customer.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new CustomerNotFoundException(id));

        if (customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateEmailException(request.getEmail());
        }
        if (customerRepository.existsByMobileNumberAndIdNot(request.getMobileNumber(), id)) {
            throw new DuplicateMobileNumberException(request.getMobileNumber());
        }

        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setEmail(request.getEmail());
        existing.setMobileNumber(request.getMobileNumber());
        existing.setDateOfBirth(request.getDateOfBirth());
        existing.setGender(request.getGender());
        existing.setAddress(request.getAddress());
        existing.setCity(request.getCity());
        existing.setState(request.getState());
        existing.setCountry(request.getCountry());
        existing.setPostalCode(request.getPostalCode());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setStatus(request.getStatus());

        Customer updated = customerRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    public String delete(UUID id, String email) {
        Customer existing = customerRepository.findById(id)
                .filter(customer -> customer.getEmail().equalsIgnoreCase(email))
                .orElseThrow(() -> new CustomerNotFoundException(id));
        customerRepository.delete(existing);
        return "Customer with email " + email + " successfully deleted";
    }

    private CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId())
                .customerId(c.getCustomerId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .mobileNumber(c.getMobileNumber())
                .dateOfBirth(c.getDateOfBirth())
                .gender(c.getGender())
                .address(c.getAddress())
                .city(c.getCity())
                .state(c.getState())
                .country(c.getCountry())
                .postalCode(c.getPostalCode())
                .status(c.getStatus())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
