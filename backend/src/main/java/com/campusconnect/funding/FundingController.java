package com.campusconnect.funding;

import com.campusconnect.common.RequestAuthGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/spring/funding")
public class FundingController {

    private final FundingService fundingService;
    private final RequestAuthGuard authGuard;

    public FundingController(FundingService fundingService, RequestAuthGuard authGuard) {
        this.fundingService = fundingService;
        this.authGuard = authGuard;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> contribute(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey,
            @Valid @RequestBody ContributeRequest request) {
        authGuard.validate(userId, internalKey);
        Map<String, Object> contribution = fundingService.contribute(userId, request.proposalId(), request.amount());
        return ResponseEntity.ok(Map.of("contribution", contribution));
    }

    @GetMapping("/proposal/{proposalId}")
    public ResponseEntity<Map<String, Object>> getProposalSummary(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey,
            @PathVariable String proposalId) {
        authGuard.validate(userId, internalKey);
        return ResponseEntity.ok(fundingService.getProposalFundingSummary(proposalId));
    }

    public record ContributeRequest(
            @NotBlank(message = "proposalId is required") String proposalId,
            @NotNull(message = "amount is required") @Positive(message = "amount must be positive") Double amount) {
    }
}
