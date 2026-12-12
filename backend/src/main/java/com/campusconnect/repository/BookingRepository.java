package com.campusconnect.repository;

import com.campusconnect.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, String> {
    List<BookingEntity> findByUserIdOrderByBookingDateDesc(String userId);
    long countByTicketIdAndStatus(String ticketId, String status);
}
