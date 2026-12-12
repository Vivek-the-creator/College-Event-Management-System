package com.campusconnect.engagement;

import com.campusconnect.common.ApiException;
import com.campusconnect.entity.CampusPointTransactionEntity;
import com.campusconnect.entity.NotificationEntity;
import com.campusconnect.entity.UserEntity;
import com.campusconnect.repository.CampusPointTransactionRepository;
import com.campusconnect.repository.NotificationRepository;
import com.campusconnect.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class EngagementService {

    private final CampusPointTransactionRepository pointsRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public EngagementService(
            CampusPointTransactionRepository pointsRepository,
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.pointsRepository = pointsRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUserPoints(String userId) {
        Integer totalPoints = pointsRepository.sumPointsByUserId(userId);
        List<CampusPointTransactionEntity> history = pointsRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<Map<String, Object>> transactions = history.stream().map(tx -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", tx.getId());
            m.put("points", tx.getPoints());
            m.put("reason", tx.getReason());
            m.put("createdAt", tx.getCreatedAt().toString());
            return m;
        }).toList();

        return Map.of(
                "totalPoints", totalPoints != null ? totalPoints : 0,
                "transactions", transactions
        );
    }

    @Transactional
    public Map<String, Object> awardPoints(String targetUserId, Integer points, String reason, String proposalId) {
        UserEntity user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Target user not found"));

        CampusPointTransactionEntity tx = new CampusPointTransactionEntity();
        tx.setUserId(targetUserId);
        tx.setPoints(points);
        tx.setReason(reason);
        CampusPointTransactionEntity savedTx = pointsRepository.save(tx);

        int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
        user.setPoints(currentPoints + points);
        userRepository.save(user);

        NotificationEntity notification = new NotificationEntity();
        notification.setUserId(targetUserId);
        notification.setTitle("Campus Points Updated");
        notification.setMessage("You earned " + points + " points: " + reason);
        notification.setProposalId(proposalId);
        notificationRepository.save(notification);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("transactionId", savedTx.getId());
        result.put("userId", targetUserId);
        result.put("pointsAwarded", points);
        result.put("newTotalPoints", user.getPoints());
        result.put("reason", reason);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getUserNotifications(String userId) {
        List<NotificationEntity> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(userId);

        List<Map<String, Object>> items = list.stream().map(n -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", n.getId());
            m.put("title", n.getTitle());
            m.put("message", n.getMessage());
            m.put("isRead", n.getIsRead());
            m.put("proposalId", n.getProposalId());
            m.put("createdAt", n.getCreatedAt().toString());
            return m;
        }).toList();

        return Map.of(
                "unreadCount", unreadCount,
                "notifications", items
        );
    }
}
