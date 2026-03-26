package com.kata.loyalty.repo;

import com.kata.loyalty.domain.PointRedemption;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointRedemptionRepository extends JpaRepository<PointRedemption, Long> {
  List<PointRedemption> findByCustomerIdOrderByRedeemedAtDesc(Long customerId);
}

