package com.campusconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "FundingContribution")
public class FundingContributionEntity {

    @Id
    private String id;

    private Double amount;
    private Instant contributionDate;
    private String proposalId;
    private String contributorId;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        }
        if (this.contributionDate == null) {
            this.contributionDate = Instant.now();
        }
    }

    public String getId() { return id; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public Instant getContributionDate() { return contributionDate; }
    public String getProposalId() { return proposalId; }
    public void setProposalId(String proposalId) { this.proposalId = proposalId; }
    public String getContributorId() { return contributorId; }
    public void setContributorId(String contributorId) { this.contributorId = contributorId; }
}
