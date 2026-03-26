package com.kata.loyalty.repo;

import com.kata.loyalty.domain.Voucher;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {
  Optional<Voucher> findByCode(String code);
}

