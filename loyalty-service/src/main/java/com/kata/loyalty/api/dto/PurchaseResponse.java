package com.kata.loyalty.api.dto;

import java.math.BigDecimal;

public record PurchaseResponse(
    Long transactionId,
    BigDecimal amount,
    BigDecimal moneyUsed,
    BigDecimal pointsUsed,
    BigDecimal pointsEarned
) {}

