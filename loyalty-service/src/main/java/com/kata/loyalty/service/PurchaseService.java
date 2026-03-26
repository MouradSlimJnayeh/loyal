package com.kata.loyalty.service;

import com.kata.loyalty.domain.Transaction;
import com.kata.loyalty.domain.TransactionType;
import com.kata.loyalty.repo.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PurchaseService {
  private static final int SCALE = 4;

  private final CustomerService customerService;
  private final LoyaltyService loyaltyService;
  private final TransactionRepository transactionRepository;
  private final LoyaltyProperties loyaltyProperties;
  private final Clock clock;

  @Transactional
  public PurchaseResult purchase(
      Long customerId,
      BigDecimal amount,
      boolean usePoints) {

    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new BadRequestException("Amount must be positive");
    }

    var customer = customerService.getOrThrow(customerId);

    BigDecimal used = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
    BigDecimal moneyUsed = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
    if (usePoints) {
      var availablePoints = loyaltyService.availableBalance(customerId).setScale(SCALE, RoundingMode.HALF_UP);
      var pointsToUse = availablePoints.min(amount.setScale(SCALE, RoundingMode.HALF_UP));
      if (pointsToUse.compareTo(BigDecimal.ZERO) > 0) {
        loyaltyService.redeem(customerId, pointsToUse, com.kata.loyalty.domain.RedemptionType.PAYMENT);
        used = pointsToUse;
      }
    }

    var remainingMoney = amount.subtract(used).setScale(SCALE, RoundingMode.HALF_UP);
    if (remainingMoney.compareTo(BigDecimal.ZERO) > 0) {
      if (customer.getBalance().compareTo(remainingMoney) < 0) {
        throw new BadRequestException("Insufficient customer balance");
      }
      customer.setBalance(customer.getBalance().subtract(remainingMoney).setScale(SCALE, RoundingMode.HALF_UP));
      moneyUsed = remainingMoney;
    }

    var tx =
        Transaction.builder()
            .customer(customer)
            .amount(amount.setScale(SCALE, RoundingMode.HALF_UP))
            .type(TransactionType.PURCHASE)
            .build();
    tx = transactionRepository.save(tx);
    var earnedPoints = BigDecimal.ZERO;
    if (!usePoints) {
      var earnedDate = LocalDate.now(clock);
      earnedPoints =
          amount
              .multiply(loyaltyProperties.earnRatePerCurrencyUnit())
              .setScale(SCALE, RoundingMode.HALF_UP);
      loyaltyService.earnPoints(customerId, earnedPoints, earnedDate, null);
    }

    return new PurchaseResult(tx.getId(), tx.getAmount(), moneyUsed, used, earnedPoints);
  }

  public record PurchaseResult(
      Long transactionId,
      BigDecimal amount,
      BigDecimal moneyUsed,
      BigDecimal pointsUsed,
      BigDecimal pointsEarned
  ) {}
}

