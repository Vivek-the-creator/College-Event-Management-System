package com.campusconnect.booking;

import com.campusconnect.common.RequestAuthGuard;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/spring/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RequestAuthGuard authGuard;

    public BookingController(BookingService bookingService, RequestAuthGuard authGuard) {
        this.bookingService = bookingService;
        this.authGuard = authGuard;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listBookings(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey) {
        authGuard.validate(userId, internalKey);
        return ResponseEntity.ok(Map.of("bookings", bookingService.getUserBookings(userId)));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createBooking(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Internal-Key", required = false) String internalKey,
            @Valid @RequestBody CreateBookingRequest request) {
        authGuard.validate(userId, internalKey);
        Map<String, Object> booking = bookingService.createBooking(userId, request.proposalId(), request.ticketId());
        return ResponseEntity.ok(Map.of("booking", booking));
    }

    public record CreateBookingRequest(
            @NotBlank(message = "proposalId is required") String proposalId,
            @NotBlank(message = "ticketId is required") String ticketId) {
    }
}
