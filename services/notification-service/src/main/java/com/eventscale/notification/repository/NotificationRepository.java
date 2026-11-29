package com.eventscale.notification.repository;

import com.eventscale.notification.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop100ByMemberIdOrderByIdDesc(Long memberId);
}
