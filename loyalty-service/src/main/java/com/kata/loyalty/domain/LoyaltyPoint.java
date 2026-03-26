package com.kata.loyalty.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "loyalty_points",
    indexes = {
      @Index(name = "idx_lp_customer_expiration", columnList = "customer_id, expiration_date"),
      @Index(name = "idx_lp_customer_status", columnList = "customer_id, status")
    })
public class LoyaltyPoint {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal points;

  @Column(nullable = false)
  private LocalDate earnedDate;

  @Column(nullable = false)
  private LocalDate expirationDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private LoyaltyPointStatus status;
}

