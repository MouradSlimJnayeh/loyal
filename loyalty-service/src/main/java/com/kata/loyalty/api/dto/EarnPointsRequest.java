package com.kata.loyalty.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EarnPointsRequest(
    @NotNull @Positive BigDecimal points,
    LocalDate earnedDate,
    LocalDate expirationDate
) {}

