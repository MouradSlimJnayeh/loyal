package com.kata.loyalty.service;

import com.kata.loyalty.domain.Customer;
import com.kata.loyalty.repo.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {
  private final CustomerRepository customerRepository;

  @Transactional
  public Customer create(Customer customer) {
    customerRepository
        .findByEmail(customer.getEmail())
        .ifPresent(existing -> {
          throw new BadRequestException("Email already exists");
        });
    return customerRepository.save(customer);
  }

  @Transactional(readOnly = true)
  public Customer getOrThrow(Long customerId) {
    return customerRepository
        .findById(customerId)
        .orElseThrow(() -> new NotFoundException("Customer not found"));
  }
}

