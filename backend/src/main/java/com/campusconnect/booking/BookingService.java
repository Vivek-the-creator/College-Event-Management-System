package com.campusconnect.booking;

import com.campusconnect.common.ApiException;
import com.campusconnect.entity.BookingEntity;
import com.campusconnect.entity.EventProposalEntity;
import com.campusconnect.entity.TicketEntity;
import com.campusconnect.repository.BookingRepository;
import com.campusconnect.repository.EventProposalRepository;
import com.campusconnect.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

@Service
public class BookingService {

    private static final String CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final EventProposalRepository proposalRepository;

    public BookingService(
            BookingRepository bookingRepository,
            TicketRepository ticketRepository,
            EventProposalRepository proposalRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.proposalRepository = proposalRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getUserBookings(String userId) {
        List<BookingEntity> bookings = bookingRepository.findByUserIdOrderByBookingDateDesc(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (BookingEntity b : bookings) {
            TicketEntity ticket = ticketRepository.findById(b.getTicketId()).orElse(null);
            EventProposalEntity proposal = proposalRepository.findById(b.getProposalId()).orElse(null);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", b.getId());
            item.put("ticketId", b.getTicketId());
            item.put("proposalId", b.getProposalId());
            item.put("userId", b.getUserId());
            item.put("status", b.getStatus());
            item.put("ticketCode", b.getTicketCode());
            item.put("bookingDate", b.getBookingDate() != null ? b.getBookingDate().toString() : null);
            item.put("ticketName", ticket != null ? ticket.getName() : "");
            item.put("ticketPrice", ticket != null ? ticket.getPrice() : 0.0);
            item.put("eventTitle", proposal != null ? proposal.getTitle() : "");
            item.put("eventDate", proposal != null && proposal.getStartDate() != null ? proposal.getStartDate().toString() : null);
            item.put("eventVenue", proposal != null ? proposal.getVenue() : "");
            result.add(item);
        }
        return result;
    }

    @Transactional
    public Map<String, Object> createBooking(String userId, String proposalId, String ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));

        if (!ticket.getProposalId().equals(proposalId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ticket does not belong to this proposal");
        }

        long bookedCount = bookingRepository.countByTicketIdAndStatus(ticketId, "CONFIRMED");
        if (bookedCount >= ticket.getCapacity()) {
            throw new ApiException(HttpStatus.CONFLICT, "Ticket is sold out");
        }

        BookingEntity booking = new BookingEntity();
        booking.setTicketId(ticketId);
        booking.setProposalId(proposalId);
        booking.setUserId(userId);
        booking.setTicketCode(generateTicketCode());

        BookingEntity saved = bookingRepository.save(booking);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", saved.getId());
        response.put("ticketId", saved.getTicketId());
        response.put("proposalId", saved.getProposalId());
        response.put("userId", saved.getUserId());
        response.put("status", saved.getStatus());
        response.put("ticketCode", saved.getTicketCode());
        response.put("bookingDate", saved.getBookingDate().toString());
        return response;
    }

    private String generateTicketCode() {
        StringBuilder sb = new StringBuilder("TKT-");
        for (int i = 0; i < 6; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
