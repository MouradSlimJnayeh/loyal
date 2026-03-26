package com.kata.loyalty.api;

import com.kata.loyalty.api.dto.BalanceResponse;
import com.kata.loyalty.api.dto.EarnPointsRequest;
import com.kata.loyalty.api.dto.LoyaltyPointResponse;
import com.kata.loyalty.api.dto.RedeemPointsRequest;
import com.kata.loyalty.api.dto.RedeemPointsResponse;
import com.kata.loyalty.api.mapper.LoyaltyPointMapper;
import com.kata.loyalty.api.mapper.PointRedemptionMapper;
import com.kata.loyalty.service.LoyaltyService;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/loyalty")
@RequiredArgsConstructor
public class LoyaltyController {
  private final LoyaltyService loyaltyService;
  private final LoyaltyPointMapper loyaltyPointMapper;
  private final PointRedemptionMapper pointRedemptionMapper;

  @PostMapping("/earn")
  @ResponseStatus(HttpStatus.CREATED)
  public LoyaltyPointResponse earn(@PathVariable Long customerId, @Valid @RequestBody EarnPointsRequest req) {
    var lp =
        loyaltyService.earnPoints(
            customerId, req.points(), req.earnedDate(), req.expirationDate());
    return loyaltyPointMapper.toResponse(lp);
  }

  @GetMapping("/balance")
  public BalanceResponse balance(@PathVariable Long customerId) {
    return new BalanceResponse(customerId, loyaltyService.availableBalance(customerId));
  }

  @PostMapping("/redeem")
  public RedeemPointsResponse redeem(@PathVariable Long customerId, @Valid @RequestBody RedeemPointsRequest req) {
    var res = loyaltyService.redeem(customerId, req.points(), req.redemptionType());
    var lines =
        res.lines().stream().map(pointRedemptionMapper::toLine).collect(Collectors.toList());
    return new RedeemPointsResponse(res.requested(), res.redeemed(), lines, res.voucherCode());
  }
}

