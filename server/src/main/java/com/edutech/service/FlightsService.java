package com.edutech.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.entity.Flights;
import com.edutech.entity.Seat;
import com.edutech.repository.FlightsRepository;

@Service
public class FlightsService {

    @Autowired
    private FlightsRepository flightsRepository;

    public List<Flights> getAllFlights() {
        return flightsRepository.findAll();
    }

    public Flights createFlight(Flights flight) {
        if (flight.getSeats() != null) {
            for (Seat seat : flight.getSeats()) {
                seat.setFlight(flight);
            }
            flight.setAvailableSeats(flight.getSeats().size());
        }
        if (flight.getDepartureDate() == null) {
            flight.setDepartureDate(LocalDate.now());
        }
        if (flight.getStatus() == null) {
            flight.setStatus(com.edutech.entity.Status.SCHEDULED);
        }
        return flightsRepository.save(flight);
    }

    public Flights updateFlight(Long id, Flights updatedFlight) {
        Flights existing = flightsRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        existing.setFlight_number(updatedFlight.getFlight_number());
        existing.setFlight_name(updatedFlight.getFlight_name());
        existing.setSource(updatedFlight.getSource());
        existing.setDestination(updatedFlight.getDestination());
        existing.setDepartureDate(updatedFlight.getDepartureDate());
        existing.setDepartureTime(updatedFlight.getDepartureTime());
        existing.setArrivalTime(updatedFlight.getArrivalTime());
        existing.setTotalSeats(updatedFlight.getTotalSeats());
        existing.setAvailableSeats(updatedFlight.getAvailableSeats());
        existing.setAvailable(updatedFlight.isAvailable());
        existing.setPrice(updatedFlight.getPrice());
        existing.setStatus(updatedFlight.getStatus());
        existing.setSeats(updatedFlight.getSeats());
        if (updatedFlight.getSeats() != null) {
            for (Seat seat : updatedFlight.getSeats()) {
                seat.setFlight(existing);
            }
        }
        return flightsRepository.save(existing);
    }

    public Flights updateFlightStatus(Long id, String status) {
        Flights existing = flightsRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        existing.setStatus(com.edutech.entity.Status.valueOf(status.toUpperCase()));
        return flightsRepository.save(existing);
    }

    public List<Flights> searchFlights(String source, String destination, LocalDate date) {
        return flightsRepository.findBySourceIgnoreCaseAndDestinationIgnoreCaseAndDepartureDate(source, destination, date);
    }

    public List<String> getDistinctSources() {
        return flightsRepository.findDistinctSources();
    }

    public List<String> getDistinctDestinations() {
        return flightsRepository.findDistinctDestinations();
    }

    public boolean checkAvailability(Long flightId, int travelerCount) {
        Flights flight = flightsRepository.findById(flightId)
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        return flight.getAvailableSeats() >= travelerCount;
    }

    public Flights getFlightById(Long id) {
        return flightsRepository.findById(id).orElseThrow(() -> new IllegalStateException("Flight not found"));
    }
}

