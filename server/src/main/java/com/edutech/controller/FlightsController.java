package com.edutech.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.edutech.entity.Flights;
import com.edutech.service.FlightsService;

@RestController
@RequestMapping("/api/flights")
public class FlightsController {

    @Autowired
    private FlightsService flightsService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Flights> createFlight(@Valid @RequestBody Flights flight) {
        return ResponseEntity.status(201).body(flightsService.createFlight(flight));
    }

    @GetMapping
    public ResponseEntity<List<Flights>> getAllFlights() {
        return ResponseEntity.ok(flightsService.getAllFlights());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Flights> updateFlight(@PathVariable Long id, @Valid @RequestBody Flights flight) {
        return ResponseEntity.ok(flightsService.updateFlight(id, flight));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Flights> updateFlightStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(flightsService.updateFlightStatus(id, body.get("status")));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('PASSENGER')")
    public ResponseEntity<List<Flights>> searchFlights(@RequestParam String source, @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(flightsService.searchFlights(source, destination, date));
    }

    @GetMapping("/source/suggest")
    @PreAuthorize("hasAuthority('PASSENGER')")
    public ResponseEntity<List<String>> suggestSource() {
        return ResponseEntity.ok(flightsService.getDistinctSources());
    }

    @GetMapping("/destination/suggest")
    @PreAuthorize("hasAuthority('PASSENGER')")
    public ResponseEntity<List<String>> suggestDestination() {
        return ResponseEntity.ok(flightsService.getDistinctDestinations());
    }

    @GetMapping("/{flightId}/check-availability")
    @PreAuthorize("hasAuthority('PASSENGER')")
    public ResponseEntity<Map<String, Boolean>> checkAvailability(@PathVariable Long flightId,
            @RequestParam int travelerCount) {
        boolean available = flightsService.checkAvailability(flightId, travelerCount);
        return ResponseEntity.ok(Map.of("available", available));
    }
}

