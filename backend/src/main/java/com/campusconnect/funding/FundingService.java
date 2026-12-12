package com.campusconnect.funding;

import com.campusconnect.common.ApiException;
import com.campusconnect.entity.EventProposalEntity;
import com.campusconnect.entity.FundingContributionEntity;
import com.campusconnect.entity.UserEntity;
import com.campusconnect.repository.EventProposalRepository;
import com.campusconnect.repository.FundingContributionRepository;
import com.campusconnect.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class FundingService {

    private final FundingContributionRepository fundingRepository;
    private final EventProposalRepository proposalRepository;
    private final UserRepository userRepository;

    public FundingService(
            FundingContributionRepository fundingRepository,
            EventProposalRepository proposalRepository,
            UserRepository userRepository) {
        this.fundingRepository = fundingRepository;
        this.proposalRepository = proposalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Map<String, Object> contribute(String contributorId, String proposalId, Double amount) {
        if (amount == null || amount <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Contribution amount must be positive");
        }

        proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event proposal not found"));

        UserEntity contributor = userRepository.findById(contributorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contributor not found"));

        FundingContributionEntity entity = new FundingContributionEntity();
        entity.setProposalId(proposalId);
        entity.setContributorId(contributorId);
        entity.setAmount(amount);

        FundingContributionEntity saved = fundingRepository.save(entity);

        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", saved.getId());
        dto.put("amount", saved.getAmount());
        dto.put("proposalId", saved.getProposalId());
        dto.put("contributor", contributor.getName());
        dto.put("date", saved.getContributionDate().toString());
        return dto;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getProposalFundingSummary(String proposalId) {
        EventProposalEntity proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event proposal not found"));

        Double totalRaised = fundingRepository.sumAmountByProposalId(proposalId);
        List<FundingContributionEntity> contributions =
                fundingRepository.findByProposalIdOrderByContributionDateDesc(proposalId);

        List<Map<String, Object>> items = new ArrayList<>();
        for (FundingContributionEntity c : contributions) {
            String contributorName = userRepository.findById(c.getContributorId())
                    .map(UserEntity::getName)
                    .orElse("Unknown");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.getId());
            row.put("amount", c.getAmount());
            row.put("contributor", contributorName);
            row.put("date", c.getContributionDate().toString());
            items.add(row);
        }

        double budget = proposal.getBudget() != null ? proposal.getBudget() : 0.0;
        double raised = totalRaised != null ? totalRaised : 0.0;

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("proposalId", proposalId);
        summary.put("budget", budget);
        summary.put("totalRaised", raised);
        summary.put("remaining", Math.max(0.0, budget - raised));
        summary.put("contributions", items);
        return summary;
    }
}
