package com.campusconnect.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "EventProposal")
public class EventProposalEntity {

    @Id
    private String id;

    private String title;
    private String category;
    private Double budget;
    private Instant startDate;
    private Instant endDate;
    private String venue;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status")
    private EventStatus status;

    private String authorId;
    private String mentorFacultyId;
    private Instant completedAt;
    private Instant updatedAt;

    public enum EventStatus {
        PENDING_FACULTY_APPROVAL,
        PENDING_ADMIN_APPROVAL,
        ACCEPTED,
        REJECTED,
        COMPLETED
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public Double getBudget() { return budget; }
    public Instant getStartDate() { return startDate; }
    public Instant getEndDate() { return endDate; }
    public String getVenue() { return venue; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
    public String getAuthorId() { return authorId; }
    public String getMentorFacultyId() { return mentorFacultyId; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
