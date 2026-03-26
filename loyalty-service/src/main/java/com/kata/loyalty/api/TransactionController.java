package com.kata.loyalty.api;

import com.kata.loyalty.api.dto.PurchaseRequest;
import com.kata.loyalty.api.dto.PurchaseResponse;
import com.kata.loyalty.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/transactions")
@RequiredArgsConstructor
public class TransactionController {
  private final PurchaseService purchaseService;

  @PostMapping("/purchase")
  @ResponseStatus(HttpStatus.CREATED)
  public PurchaseResponse purchase(@PathVariable Long customerId, @Valid @RequestBody PurchaseRequest req) {
    var res =
        purchaseService.purchase(
            customerId,
            req.amount(),
            req.usePoints());
    return new PurchaseResponse(res.transactionId(), res.amount(), res.moneyUsed(), res.pointsUsed(), res.pointsEarned());
  }
}

