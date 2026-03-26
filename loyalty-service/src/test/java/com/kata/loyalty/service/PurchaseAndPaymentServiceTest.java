package com.kata.loyalty.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kata.loyalty.domain.Customer;
import com.kata.loyalty.domain.RedemptionType;
import com.kata.loyalty.domain.Transaction;
import com.kata.loyalty.repo.TransactionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class PurchaseAndPaymentServiceTest {
  private CustomerService customerService;
  private LoyaltyService loyaltyService;
  private TransactionRepository transactionRepository;
  private PurchaseService purchaseService;

  @BeforeEach
  void setUp() {
    customerService = Mockito.mock(CustomerService.class);
    loyaltyService = Mockito.mock(LoyaltyService.class);
    transactionRepository = Mockito.mock(TransactionRepository.class);
    var props = new LoyaltyProperties(365, 14, new BigDecimal("1.0"));
    Clock clock = Clock.fixed(Instant.parse("2026-03-26T00:00:00Z"), ZoneOffset.UTC);

    purchaseService = new PurchaseService(customerService, loyaltyService, transactionRepository, props, clock);
  }

  @Test
  void purchaseWithoutPointsShouldUseBalanceAndEarnPoints() {
    var customer =
        Customer.builder()
            .id(1L)
            .name("M")
            .email("m@x.com")
            .balance(new BigDecimal("200.0000"))
            .build();
    when(customerService.getOrThrow(1L)).thenReturn(customer);
    when(transactionRepository.save(any(Transaction.class)))
        .thenAnswer(
            i -> {
              Transaction tx = i.getArgument(0);
              tx.setId(77L);
              return tx;
            });

    var res = purchaseService.purchase(1L, new BigDecimal("50"), "TX-1", false);

    assertEquals(new BigDecimal("150.0000"), customer.getBalance());
    assertEquals(new BigDecimal("50.0000"), res.moneyUsed());
    assertEquals(new BigDecimal("0.0000"), res.pointsUsed());
    assertEquals(new BigDecimal("50.0000"), res.pointsEarned());
    verify(loyaltyService).earnPoints(eq(1L), eq(new BigDecimal("50.0000")), any(), eq(null));
    verify(loyaltyService, never()).redeem(any(), any(), any(), any());
  }

  @Test
  void purchaseWithPointsShouldUsePointsThenBalanceAndStillEarn() {
    var customer =
        Customer.builder()
            .id(1L)
            .name("M")
            .email("m@x.com")
            .balance(new BigDecimal("100.0000"))
            .build();
    when(customerService.getOrThrow(1L)).thenReturn(customer);
    when(transactionRepository.save(any(Transaction.class)))
        .thenAnswer(
            i -> {
              Transaction tx = i.getArgument(0);
              tx.setId(88L);
              return tx;
            });

    when(loyaltyService.availableBalance(1L)).thenReturn(new BigDecimal("10.0000"));

    var res = purchaseService.purchase(1L, new BigDecimal("30"), "INV-1", true);

    assertEquals(new BigDecimal("80.0000"), customer.getBalance());
    assertEquals(new BigDecimal("20.0000"), res.moneyUsed());
    assertEquals(new BigDecimal("10.0000"), res.pointsUsed());
    assertEquals(new BigDecimal("30.0000"), res.pointsEarned());
    verify(loyaltyService).redeem(1L, new BigDecimal("10.0000"), RedemptionType.PAYMENT, "INV-1");
  }

  @Test
  void purchaseShouldFailWhenBalanceInsufficient() {
    var customer =
        Customer.builder()
            .id(1L)
            .name("M")
            .email("m@x.com")
            .balance(new BigDecimal("10.0000"))
            .build();
    when(customerService.getOrThrow(1L)).thenReturn(customer);

    assertThrows(
        BadRequestException.class,
        () -> purchaseService.purchase(1L, new BigDecimal("50"), "TX-2", false));
  }
}

