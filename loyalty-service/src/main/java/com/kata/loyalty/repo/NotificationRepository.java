package com.kata.loyalty.repo;

import com.kata.loyalty.domain.Notification;
import com.kata.loyalty.domain.NotificationType;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
  List<Notification> findByCustomerIdOrderBySentDateDesc(Long customerId);

  boolean existsByCustomerIdAndTypeAndSentDate(Long customerId, NotificationType type, LocalDate sentDate);
}

