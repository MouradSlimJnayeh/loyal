package com.kata.loyalty.api.dto;

import com.kata.loyalty.domain.RedemptionType;
import java.math.BigDecimal;
import java.time.Instant;

public record RedemptionLineResponse(
    Long redemptionId,
    Long loyaltyPointId,
    BigDecimal pointsUsed,
    RedemptionType redemptionType,
    String targetReference,
    Instant redeemedAt
) {}

