package com.kata.loyalty.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CustomerResponse(
    Long id,
    String name,
    String email,
    BigDecimal balance,
    Instant createdAt
) {}

