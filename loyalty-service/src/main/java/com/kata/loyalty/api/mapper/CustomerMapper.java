package com.kata.loyalty.api.mapper;

import com.kata.loyalty.api.dto.CustomerCreateRequest;
import com.kata.loyalty.api.dto.CustomerResponse;
import com.kata.loyalty.domain.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "balance", source = "initialBalance")
  Customer toEntity(CustomerCreateRequest req);

  CustomerResponse toResponse(Customer customer);
}

