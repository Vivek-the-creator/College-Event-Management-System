package com.campusconnect.engagement;

import com.campusconnect.common.RequestAuthGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/spring/engagement")
public class EngagementController {

    private final EngagementService engagementService;
    private final RequestAuthGuard authGuard;

    public EngagementController(EngagementService engagementService, RequestAuthGuard authGuard) {
        this.engagementService = engagementService;
        this.authGuard = authGuard;
    }

    @GetMapping("/points")
    public ResponseEntity<Map<String, Object>> getPoints(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey) {
        authGuard.validate(userId, internalKey);
        return ResponseEntity.ok(engagementService.getUserPoints(userId));
    }

    @PostMapping("/points/award")
    public ResponseEntity<Map<String, Object>> awardPoints(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey,
            @Valid @RequestBody AwardPointsRequest request) {
        authGuard.validateAdmin(userId, role, internalKey);
        return ResponseEntity.ok(engagementService.awardPoints(
                request.targetUserId(), request.points(), request.reason(), request.proposalId()));
    }

    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> getNotifications(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey) {
        authGuard.validate(userId, internalKey);
        return ResponseEntity.ok(engagementService.getUserNotifications(userId));
    }

    public record AwardPointsRequest(
            @NotBlank(message = "targetUserId is required") String targetUserId,
            @NotNull(message = "points is required") Integer points,
            @NotBlank(message = "reason is required") String reason,
            String proposalId) {
    }
}
