package com.kata.loyalty.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.kata.loyalty.domain.Customer;
import com.kata.loyalty.domain.LoyaltyPoint;
import com.kata.loyalty.domain.LoyaltyPointStatus;
import com.kata.loyalty.domain.PointRedemption;
import com.kata.loyalty.domain.RedemptionType;
import com.kata.loyalty.repo.CharityDonationRepository;
import com.kata.loyalty.repo.LoyaltyPointRepository;
import com.kata.loyalty.repo.PointRedemptionRepository;
import com.kata.loyalty.repo.VoucherRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class LoyaltyServiceTest {
  private CustomerService customerService;
  private LoyaltyPointRepository loyaltyPointRepository;
  private PointRedemptionRepository pointRedemptionRepository;
  private VoucherRepository voucherRepository;
  private CharityDonationRepository charityDonationRepository;
  private VoucherCodeGenerator voucherCodeGenerator;
  private LoyaltyService loyaltyService;

  @BeforeEach
  void setUp() {
    customerService = Mockito.mock(CustomerService.class);
    loyaltyPointRepository = Mockito.mock(LoyaltyPointRepository.class);
    pointRedemptionRepository = Mockito.mock(PointRedemptionRepository.class);
    voucherRepository = Mockito.mock(VoucherRepository.class);
    charityDonationRepository = Mockito.mock(CharityDonationRepository.class);
    voucherCodeGenerator = Mockito.mock(VoucherCodeGenerator.class);
    var props = new LoyaltyProperties(365, 14, new BigDecimal("1.0"));
    Clock clock = Clock.fixed(Instant.parse("2026-03-26T00:00:00Z"), ZoneOffset.UTC);

    loyaltyService =
        new LoyaltyService(
            customerService,
            loyaltyPointRepository,
            pointRedemptionRepository,
            voucherRepository,
            charityDonationRepository,
            voucherCodeGenerator,
            props,
            clock);
  }

  @Test
  void redeemShouldConsumeEarlierExpiringPointsFirst() {
    var customer = Customer.builder().id(1L).name("A").email("a@x.com").balance(BigDecimal.TEN).build();
    when(customerService.getOrThrow(1L)).thenReturn(customer);

    var firstBucket =
        LoyaltyPoint.builder()
            .id(11L)
            .customer(customer)
            .points(new BigDecimal("30.0000"))
            .earnedDate(LocalDate.of(2026, 1, 1))
            .expirationDate(LocalDate.of(2026, 4, 1))
            .status(LoyaltyPointStatus.AVAILABLE)
            .build();
    var secondBucket =
        LoyaltyPoint.builder()
            .id(12L)
            .customer(customer)
            .points(new BigDecimal("50.0000"))
            .earnedDate(LocalDate.of(2026, 2, 1))
            .expirationDate(LocalDate.of(2026, 5, 1))
            .status(LoyaltyPointStatus.AVAILABLE)
            .build();

    when(loyaltyPointRepository.findRedeemableForUpdate(eq(1L), any(), eq(LocalDate.of(2026, 3, 26))))
        .thenReturn(List.of(firstBucket, secondBucket));
    when(loyaltyPointRepository.save(any(LoyaltyPoint.class))).thenAnswer(i -> i.getArgument(0));
    when(pointRedemptionRepository.save(any(PointRedemption.class))).thenAnswer(i -> i.getArgument(0));

    var result = loyaltyService.redeem(1L, new BigDecimal("40"), RedemptionType.PAYMENT, "ORDER-1");

    assertEquals(new BigDecimal("40.0000"), result.redeemed());
    assertEquals(new BigDecimal("0.0000"), firstBucket.getPoints());
    assertEquals(LoyaltyPointStatus.REDEEMED, firstBucket.getStatus());
    assertEquals(new BigDecimal("40.0000"), secondBucket.getPoints());
    assertEquals(LoyaltyPointStatus.PARTIALLY_REDEEMED, secondBucket.getStatus());
    assertEquals(2, result.lines().size());
  }

  @Test
  void redeemShouldFailWhenInsufficientPoints() {
    var customer = Customer.builder().id(1L).name("A").email("a@x.com").balance(BigDecimal.TEN).build();
    when(customerService.getOrThrow(1L)).thenReturn(customer);
    when(loyaltyPointRepository.findRedeemableForUpdate(eq(1L), any(), eq(LocalDate.of(2026, 3, 26))))
        .thenReturn(List.of());

    assertThrows(
        BadRequestException.class,
        () -> loyaltyService.redeem(1L, new BigDecimal("10"), RedemptionType.PAYMENT, "ORDER-2"));
  }
}

