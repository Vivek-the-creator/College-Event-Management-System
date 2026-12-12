package com.campusconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "Booking")
public class BookingEntity {

    @Id
    private String id;

    private String ticketId;
    private String proposalId;
    private String userId;
    private String status;
    private Instant bookingDate;
    private String ticketCode;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        }
        if (this.status == null) {
            this.status = "CONFIRMED";
        }
        if (this.bookingDate == null) {
            this.bookingDate = Instant.now();
        }
    }

    public String getId() { return id; }
    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getProposalId() { return proposalId; }
    public void setProposalId(String proposalId) { this.proposalId = proposalId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getBookingDate() { return bookingDate; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
}
