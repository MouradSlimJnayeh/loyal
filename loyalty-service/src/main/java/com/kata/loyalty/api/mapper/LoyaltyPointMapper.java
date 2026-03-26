package com.kata.loyalty.api.mapper;

import com.kata.loyalty.api.dto.LoyaltyPointResponse;
import com.kata.loyalty.domain.LoyaltyPoint;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoyaltyPointMapper {
  LoyaltyPointResponse toResponse(LoyaltyPoint lp);
}

