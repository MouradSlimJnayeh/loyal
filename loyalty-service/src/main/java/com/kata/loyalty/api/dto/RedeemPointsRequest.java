package com.kata.loyalty.api.dto;

import com.kata.loyalty.domain.RedemptionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RedeemPointsRequest(
    @NotNull @Positive BigDecimal points,
    @NotNull RedemptionType redemptionType
) {}

