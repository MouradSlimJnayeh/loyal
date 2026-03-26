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
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "point_redemptions",
    indexes = {
      @Index(name = "idx_pr_customer_redeemed", columnList = "customer_id, redeemed_at"),
      @Index(name = "idx_pr_points_id", columnList = "points_id")
    })
public class PointRedemption {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "points_id", nullable = false)
  private LoyaltyPoint points;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal pointsUsed;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private RedemptionType redemptionType;

  @Column(length = 128)
  private String targetReference;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant redeemedAt;
}

