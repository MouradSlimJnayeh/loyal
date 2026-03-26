package com.kata.loyalty.repo;

import com.kata.loyalty.domain.CharityDonation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CharityDonationRepository extends JpaRepository<CharityDonation, Long> {}

