package com.kata.loyalty.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "loyalty.points")
public record LoyaltyProperties(
    @DefaultValue("365") int defaultExpirationDays,
    @DefaultValue("14") int expirationNotifyDaysBefore,
    @DefaultValue("1.0") java.math.BigDecimal earnRatePerCurrencyUnit
) {}

