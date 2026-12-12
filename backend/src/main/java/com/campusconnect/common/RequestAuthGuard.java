package com.campusconnect.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RequestAuthGuard {

    @Value("${campusconnect.internal.secret:}")
    private String internalSecret;

    public void validate(String userId, String providedSecret) {
        if (internalSecret != null && !internalSecret.isBlank()) {
            if (providedSecret == null || !internalSecret.equals(providedSecret)) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid internal service key");
            }
        }
        if (userId == null || userId.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized: missing X-User-Id header");
        }
    }

    public void validateAdmin(String userId, String role, String providedSecret) {
        validate(userId, providedSecret);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Forbidden: ADMIN role required");
        }
    }
}
