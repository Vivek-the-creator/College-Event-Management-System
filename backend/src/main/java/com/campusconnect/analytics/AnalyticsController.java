package com.campusconnect.analytics;

import com.campusconnect.common.RequestAuthGuard;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/spring/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final RequestAuthGuard authGuard;

    public AnalyticsController(AnalyticsService analyticsService, RequestAuthGuard authGuard) {
        this.analyticsService = analyticsService;
        this.authGuard = authGuard;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey) {
        authGuard.validate(userId, internalKey);
        return ResponseEntity.ok(analyticsService.getPlatformSummary());
    }
}
