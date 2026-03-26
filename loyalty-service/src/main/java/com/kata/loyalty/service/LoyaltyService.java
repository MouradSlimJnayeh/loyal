package com.kata.loyalty.service;

import com.kata.loyalty.domain.CharityDonation;
import com.kata.loyalty.domain.Customer;
import com.kata.loyalty.domain.LoyaltyPoint;
import com.kata.loyalty.domain.LoyaltyPointStatus;
import com.kata.loyalty.domain.PointRedemption;
import com.kata.loyalty.domain.RedemptionType;
import com.kata.loyalty.domain.Voucher;
import com.kata.loyalty.repo.CharityDonationRepository;
import com.kata.loyalty.repo.LoyaltyPointRepository;
import com.kata.loyalty.repo.PointRedemptionRepository;
import com.kata.loyalty.repo.VoucherRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoyaltyService {
  private static final int SCALE = 4;

  private final CustomerService customerService;
  private final LoyaltyPointRepository loyaltyPointRepository;
  private final PointRedemptionRepository pointRedemptionRepository;
  private final VoucherRepository voucherRepository;
  private final CharityDonationRepository charityDonationRepository;
  private final VoucherCodeGenerator voucherCodeGenerator;
  private final LoyaltyProperties loyaltyProperties;
  private final Clock clock;

  @Transactional
  public LoyaltyPoint earnPoints(Long customerId, BigDecimal points, LocalDate earnedDate, LocalDate expirationDate) {
    var customer = customerService.getOrThrow(customerId);
    var today = LocalDate.now(clock);
    var earned = earnedDate != null ? earnedDate : today;
    var expires = expirationDate != null ? expirationDate : earned.plusDays(loyaltyProperties.defaultExpirationDays());

    if (points == null || points.compareTo(BigDecimal.ZERO) <= 0) {
      throw new BadRequestException("Points must be positive");
    }
    if (!expires.isAfter(earned)) {
      throw new BadRequestException("Expiration date must be after earned date");
    }

    var lp =
        LoyaltyPoint.builder()
            .customer(customer)
            .points(points.setScale(SCALE, RoundingMode.HALF_UP))
            .earnedDate(earned)
            .expirationDate(expires)
            .status(LoyaltyPointStatus.AVAILABLE)
            .build();
    return loyaltyPointRepository.save(lp);
  }

  @Transactional(readOnly = true)
  public BigDecimal availableBalance(Long customerId) {
    customerService.getOrThrow(customerId);
    return loyaltyPointRepository.availableBalance(customerId, LocalDate.now(clock)).setScale(SCALE, RoundingMode.HALF_UP);
  }

  @Transactional
  public RedeemResult redeem(Long customerId, BigDecimal requested, RedemptionType redemptionType) {
    if (requested == null || requested.compareTo(BigDecimal.ZERO) <= 0) {
      throw new BadRequestException("Points must be positive");
    }
    if (redemptionType == null) {
      throw new BadRequestException("Redemption type is required");
    }

    Customer customer = customerService.getOrThrow(customerId);
    var today = LocalDate.now(clock);

    var redeemable =
        loyaltyPointRepository.findRedeemableForUpdate(
            customerId, EnumSet.of(LoyaltyPointStatus.AVAILABLE, LoyaltyPointStatus.PARTIALLY_REDEEMED), today);

    BigDecimal remaining = requested.setScale(SCALE, RoundingMode.HALF_UP);
    List<PointRedemption> lines = new ArrayList<>();

    for (var lp : redeemable) {
      if (remaining.compareTo(BigDecimal.ZERO) == 0) break;
      var usable = lp.getPoints();
      if (usable.compareTo(BigDecimal.ZERO) <= 0) continue;

      var use = usable.min(remaining);
      if (use.compareTo(BigDecimal.ZERO) <= 0) continue;

      lp.setPoints(usable.subtract(use).setScale(SCALE, RoundingMode.HALF_UP));
      lp.setStatus(lp.getPoints().compareTo(BigDecimal.ZERO) == 0 ? LoyaltyPointStatus.REDEEMED : LoyaltyPointStatus.PARTIALLY_REDEEMED);
      loyaltyPointRepository.save(lp);

      var pr =
          PointRedemption.builder()
              .customer(customer)
              .points(lp)
              .pointsUsed(use)
              .redemptionType(redemptionType)
              .build();
      lines.add(pointRedemptionRepository.save(pr));

      remaining = remaining.subtract(use).setScale(SCALE, RoundingMode.HALF_UP);
    }

    var redeemed = requested.subtract(remaining).setScale(SCALE, RoundingMode.HALF_UP);
    if (redeemed.compareTo(requested) < 0) {
      throw new BadRequestException("Insufficient points");
    }

    String voucherCode = null;
    if (redemptionType == RedemptionType.VOUCHER) {
      voucherCode = createVoucher(lines, redeemed);
    } else if (redemptionType == RedemptionType.CHARITY) {
      createDonation(lines, redeemed, today);
    }

    return new RedeemResult(requested, redeemed, lines, voucherCode);
  }

  private String createVoucher(List<PointRedemption> lines, BigDecimal value) {
    if (lines.isEmpty()) return null;
    // Model is 1 voucher per redemption, but redemption is line-based (one line per points bucket).
    // We generate a single voucher tied to the first line and keep additional lines only as audit.
    String code;
    do {
      code = voucherCodeGenerator.generate(12);
    } while (voucherRepository.findByCode(code).isPresent());

    Voucher v =
        Voucher.builder()
            .redemption(lines.get(0))
            .code(code)
            .value(value)
            .validUntil(LocalDate.now(clock).plusDays(90))
            .isUsed(false)
            .build();
    voucherRepository.save(v);
    return code;
  }

  private void createDonation(List<PointRedemption> lines, BigDecimal amount, LocalDate today) {
    if (lines.isEmpty()) return;
    CharityDonation d =
        CharityDonation.builder()
            .redemption(lines.get(0))
            .charityName("Red Cressent")
            .donationAmount(amount)
            .donationDate(today)
            .taxReceiptId(null)
            .build();
    charityDonationRepository.save(d);
  }

  public record RedeemResult(
      BigDecimal requested,
      BigDecimal redeemed,
      List<PointRedemption> lines,
      String voucherCode
  ) {}
}

