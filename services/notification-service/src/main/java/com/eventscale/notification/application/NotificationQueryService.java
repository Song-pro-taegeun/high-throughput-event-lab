package com.eventscale.notification.application;

import com.eventscale.notification.dto.NotificationResponse;
import com.eventscale.notification.repository.NotificationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {
    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getByMember(Long memberId) {
        return notificationRepository.findTop100ByMemberIdOrderByIdDesc(memberId).stream()
                .map(NotificationResponse::from)
                .toList();
    }
}
