package com.edutech.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edutech.service.BookingValidationService;

@RestController
@RequestMapping("/api/booking")
public class BookingValidationController {

    @Autowired
    private BookingValidationService bookingValidationService;

    @PostMapping("/check-seat-availability")
    public ResponseEntity<Boolean> checkSeatAvailability(@RequestParam Long flightId,
            @RequestBody List<String> seatNumbers) {
        return ResponseEntity.ok(bookingValidationService.checkSeatAvailability(flightId, seatNumbers));
    }

    @GetMapping("/validate-seats")
    public ResponseEntity<Boolean> validateSeatAvailability(@RequestParam Long flightId,
            @RequestParam int travelerCount) {
        return ResponseEntity.ok(bookingValidationService.validateSeatAvailability(flightId, travelerCount));
    }
}

