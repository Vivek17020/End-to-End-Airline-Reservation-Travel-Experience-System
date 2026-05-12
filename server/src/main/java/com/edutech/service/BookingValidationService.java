package com.edutech.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.entity.Flights;
import com.edutech.entity.Seat;
import com.edutech.repository.FlightsRepository;
import com.edutech.repository.SeatRepository;

@Service
public class BookingValidationService {

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private FlightsRepository flightsRepository;

    public boolean checkSeatAvailability(Long flightId, List<String> seatNumbers) {
        List<Seat> seats = seatRepository.findByFlightIdAndSeatNumberIn(flightId, seatNumbers);
        return seats.size() == seatNumbers.size() && seats.stream().allMatch(seat -> seat.isAvailable() && !seat.isBlocked());
    }

    public boolean validateSeatAvailability(Long flightId, int travelerCount) {
        Flights flight = flightsRepository.findById(flightId)
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        return flight.getAvailableSeats() >= travelerCount;
    }
}

