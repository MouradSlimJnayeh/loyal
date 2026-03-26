package com.kata.loyalty.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record RedeemPointsResponse(
    BigDecimal requested,
    BigDecimal redeemed,
    List<RedemptionLineResponse> lines,
    String voucherCode
) {}

