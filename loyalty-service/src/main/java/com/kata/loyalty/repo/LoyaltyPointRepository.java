package com.kata.loyalty.repo;

import com.kata.loyalty.domain.LoyaltyPoint;
import com.kata.loyalty.domain.LoyaltyPointStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface LoyaltyPointRepository extends JpaRepository<LoyaltyPoint, Long> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      select lp from LoyaltyPoint lp
      where lp.customer.id = :customerId
        and lp.status in :statuses
        and lp.expirationDate > :today
      order by lp.expirationDate asc, lp.earnedDate asc, lp.id asc
      """)
  List<LoyaltyPoint> findRedeemableForUpdate(
      @Param("customerId") Long customerId,
      @Param("statuses") Collection<LoyaltyPointStatus> statuses,
      @Param("today") LocalDate today);

  @Query(
      """
      select lp from LoyaltyPoint lp
      where lp.status in ('AVAILABLE','PARTIALLY_REDEEMED')
        and lp.expirationDate = :expirationDate
      """)
  List<LoyaltyPoint> findExpiringOn(@Param("expirationDate") LocalDate expirationDate);

  @Query(
      """
      select coalesce(sum(lp.points), 0) from LoyaltyPoint lp
      where lp.customer.id = :customerId
        and lp.status in ('AVAILABLE','PARTIALLY_REDEEMED')
        and lp.expirationDate > :today
      """)
  java.math.BigDecimal availableBalance(@Param("customerId") Long customerId, @Param("today") LocalDate today);
}

