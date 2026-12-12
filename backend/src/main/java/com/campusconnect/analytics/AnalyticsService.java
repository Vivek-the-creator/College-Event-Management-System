package com.campusconnect.analytics;

import com.campusconnect.repository.BookingRepository;
import com.campusconnect.repository.EventProposalRepository;
import com.campusconnect.repository.FundingContributionRepository;
import com.campusconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    private final EventProposalRepository proposalRepository;
    private final UserRepository userRepository;
    private final FundingContributionRepository fundingRepository;
    private final BookingRepository bookingRepository;

    public AnalyticsService(
            EventProposalRepository proposalRepository,
            UserRepository userRepository,
            FundingContributionRepository fundingRepository,
            BookingRepository bookingRepository) {
        this.proposalRepository = proposalRepository;
        this.userRepository = userRepository;
        this.fundingRepository = fundingRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPlatformSummary() {
        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (Object[] row : proposalRepository.countByStatus()) {
            statusBreakdown.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        Map<String, Long> categoryBreakdown = new LinkedHashMap<>();
        for (Object[] row : proposalRepository.countByCategory()) {
            categoryBreakdown.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        Double totalFunding = fundingRepository.sumTotalFunding();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalProposals", proposalRepository.count());
        summary.put("totalUsers", userRepository.count());
        summary.put("totalBookings", bookingRepository.count());
        summary.put("totalFundingRaised", totalFunding != null ? totalFunding : 0.0);
        summary.put("statusBreakdown", statusBreakdown);
        summary.put("categoryBreakdown", categoryBreakdown);
        return summary;
    }
}
