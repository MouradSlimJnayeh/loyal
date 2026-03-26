package com.kata.loyalty.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PurchaseRequest(
    @NotNull @Positive BigDecimal amount,
    @NotNull Boolean usePoints
) {}

