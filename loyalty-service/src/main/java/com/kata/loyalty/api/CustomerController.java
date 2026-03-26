package com.kata.loyalty.api;

import com.kata.loyalty.api.dto.CustomerCreateRequest;
import com.kata.loyalty.api.dto.CustomerResponse;
import com.kata.loyalty.api.mapper.CustomerMapper;
import com.kata.loyalty.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
  private final CustomerService customerService;
  private final CustomerMapper customerMapper;

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CustomerResponse create(@Valid @RequestBody CustomerCreateRequest req) {
    var saved = customerService.create(customerMapper.toEntity(req));
    return customerMapper.toResponse(saved);
  }
}

