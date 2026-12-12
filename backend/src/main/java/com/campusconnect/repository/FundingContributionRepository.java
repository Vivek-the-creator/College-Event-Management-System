package com.campusconnect.repository;

import com.campusconnect.entity.FundingContributionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FundingContributionRepository extends JpaRepository<FundingContributionEntity, String> {

    List<FundingContributionEntity> findByProposalIdOrderByContributionDateDesc(String proposalId);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FundingContributionEntity f WHERE f.proposalId = :proposalId")
    Double sumAmountByProposalId(@Param("proposalId") String proposalId);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FundingContributionEntity f")
    Double sumTotalFunding();
}
