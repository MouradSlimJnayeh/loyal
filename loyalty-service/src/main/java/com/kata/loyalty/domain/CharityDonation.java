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
@Table(name = "charity_donations", indexes = {@Index(name = "idx_cd_redemption", columnList = "redemption_id", unique = true)})
public class CharityDonation {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "redemption_id", nullable = false, unique = true)
  private PointRedemption redemption;

  @Column(nullable = false, length = 128)
  private String charityName;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal donationAmount;

  @Column(nullable = false)
  private LocalDate donationDate;

  @Column(length = 128)
  private String taxReceiptId;
}

