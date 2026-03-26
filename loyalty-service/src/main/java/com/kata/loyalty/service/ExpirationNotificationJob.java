package com.kata.loyalty.service;

import com.kata.loyalty.domain.Notification;
import com.kata.loyalty.domain.NotificationType;
import com.kata.loyalty.repo.LoyaltyPointRepository;
import com.kata.loyalty.repo.NotificationRepository;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ExpirationNotificationJob {
  private final LoyaltyPointRepository loyaltyPointRepository;
  private final NotificationRepository notificationRepository;
  private final LoyaltyProperties loyaltyProperties;
  private final Clock clock;

  @Scheduled(cron = "0 0 9 * * *") // daily at 09:00
  @Transactional
  public void notifyExpiringSoon() {
    var today = LocalDate.now(clock);
    var target = today.plusDays(loyaltyProperties.expirationNotifyDaysBefore());

    var expiring = loyaltyPointRepository.findExpiringOn(target);
    for (var lp : expiring) {
      var customerId = lp.getCustomer().getId();
      if (notificationRepository.existsByCustomerIdAndTypeAndSentDate(customerId, NotificationType.POINTS_EXPIRING_SOON, today)) {
        continue;
      }
      var n =
          Notification.builder()
              .customer(lp.getCustomer())
              .type(NotificationType.POINTS_EXPIRING_SOON)
              .sentDate(today)
              .isRead(false)
              .message("You have points expiring on " + lp.getExpirationDate() + ". Use them before they expire.")
              .build();
      notificationRepository.save(n);
    }
  }
}

