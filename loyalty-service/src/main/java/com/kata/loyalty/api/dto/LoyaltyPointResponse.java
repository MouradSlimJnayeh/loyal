package com.kata.loyalty.api.dto;

import com.kata.loyalty.domain.LoyaltyPointStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record LoyaltyPointResponse(
    Long id,
    BigDecimal points,
    LocalDate earnedDate,
    LocalDate expirationDate,
    LoyaltyPointStatus status
) {}

