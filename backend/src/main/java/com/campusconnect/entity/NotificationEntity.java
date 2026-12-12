package com.campusconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "Notification")
public class NotificationEntity {

    @Id
    private String id;

    private String userId;
    private String title;
    private String message;
    private Boolean isRead;
    private Instant createdAt;
    private String proposalId;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        }
        if (this.title == null) {
            this.title = "";
        }
        if (this.isRead == null) {
            this.isRead = false;
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public Instant getCreatedAt() { return createdAt; }
    public String getProposalId() { return proposalId; }
    public void setProposalId(String proposalId) { this.proposalId = proposalId; }
}
