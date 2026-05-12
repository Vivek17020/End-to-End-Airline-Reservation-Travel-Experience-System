package com.edutech.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.edutech.dto.BookSeatsRequest;
import com.edutech.entity.Bookings;
import com.edutech.entity.User;
import com.edutech.service.BookingService;
import com.edutech.service.UserService;

@RestController
@RequestMapping("/api/booking")
public class BookingsController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @PostMapping("/book-seats")
    public ResponseEntity<Bookings> bookSeats(@RequestBody BookSeatsRequest request) {
        return ResponseEntity.ok(bookingService.bookSeats(request));
    }

    @PostMapping("/book")
    public ResponseEntity<Bookings> bookSeatsAlias(@RequestParam Long flightId, @RequestParam String seatNumbers,
            Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.getUserByUsername(userDetails.getUsername());
        BookSeatsRequest request = new BookSeatsRequest();
        request.setFlightId(flightId);
        request.setSeatNumbers(java.util.Arrays.asList(seatNumbers.split(",")));
        request.setUserId(user.getId());
        return ResponseEntity.ok(bookingService.bookSeats(request));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Bookings>> getMyBookings(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.getUserByUsername(userDetails.getUsername());
        return ResponseEntity.ok(bookingService.getBookingsForUser(user.getId()));
    }

    @GetMapping("/bookingList")
    public ResponseEntity<List<Bookings>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Bookings> updateBookingStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, body.get("status")));
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/ticket/{id}")
    public ResponseEntity<byte[]> downloadTicket(@PathVariable Long id) {
        byte[] pdf = bookingService.downloadTicket(id);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=boarding-ticket.pdf")
                .body(pdf);
    }
}

