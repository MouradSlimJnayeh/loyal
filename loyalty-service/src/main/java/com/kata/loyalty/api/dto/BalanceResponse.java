package com.kata.loyalty.api.dto;

import java.math.BigDecimal;

public record BalanceResponse(
    Long customerId,
    BigDecimal availablePoints
) {}

