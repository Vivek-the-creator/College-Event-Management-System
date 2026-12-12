package com.campusconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Ticket")
public class TicketEntity {

    @Id
    private String id;

    private String name;
    private Double price;
    private Integer capacity;
    private String bookingWindow;
    private String proposalId;

    public String getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }
    public Integer getCapacity() { return capacity; }
    public String getBookingWindow() { return bookingWindow; }
    public String getProposalId() { return proposalId; }
}
