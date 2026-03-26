package com.kata.loyalty.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@Table(name = "vouchers", indexes = {@Index(name = "idx_voucher_code", columnList = "code", unique = true)})
public class Voucher {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "redemption_id", nullable = false, unique = true)
  private PointRedemption redemption;

  @Column(nullable = false, unique = true, length = 64)
  private String code;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal value;

  @Column(nullable = false)
  private LocalDate validUntil;

  @Column(nullable = false)
  private boolean isUsed;
}

