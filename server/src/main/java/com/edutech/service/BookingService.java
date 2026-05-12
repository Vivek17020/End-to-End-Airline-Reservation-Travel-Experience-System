
package com.edutech.service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.dto.BookSeatsRequest;
import com.edutech.entity.Bookings;
import com.edutech.entity.Flights;
import com.edutech.entity.PaymentStatus;
import com.edutech.entity.Seat;
import com.edutech.entity.User;
import com.edutech.repository.BookingRepository;
import com.edutech.repository.FlightsRepository;
import com.edutech.repository.SeatRepository;
import com.edutech.repository.UserRepository;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightsRepository flightsRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Bookings bookSeats(BookSeatsRequest request) {
        Flights flight = flightsRepository.findById(request.getFlightId())
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        List<Seat> seats = seatRepository.findByFlightIdAndSeatNumberIn(request.getFlightId(), request.getSeatNumbers());
        if (seats.size() != request.getSeatNumbers().size()) {
            throw new IllegalStateException("One or more seats are invalid");
        }
        for (Seat seat : seats) {
            if (!seat.isAvailable() || seat.isBlocked()) {
                throw new IllegalStateException("Seat not available: " + seat.getSeatNumber());
            }
            seat.setAvailable(false);
        }
        seatRepository.saveAll(seats);

        flight.setAvailableSeats(Math.max(0, flight.getAvailableSeats() - seats.size()));
        flightsRepository.save(flight);

        Bookings booking = new Bookings();
        booking.setFlight(flight);
        booking.setUser(user);
        booking.setSeatNumbers(String.join(",", request.getSeatNumbers()));
        booking.setPaymentStatus(PaymentStatus.SUCCESS);
        booking.setStatus("CONFIRMED");
        booking.setPnr(UUID.randomUUID().toString());
        booking.setBookingDate(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    public List<Bookings> getBookingsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found"));
        return bookingRepository.findByUser(user);
    }

    public List<Bookings> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Bookings updateBookingStatus(Long id, String status) {
        Bookings booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Booking not found"));
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    public byte[] downloadTicket(Long bookingId) {
        Bookings booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalStateException("Booking not found"));
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();
            document.add(new Paragraph("Boarding Pass"));
            document.add(new Paragraph("PNR: " + booking.getPnr()));
            document.add(new Paragraph("Username: " + booking.getUser().getUsername()));
            document.add(new Paragraph("Flight: " + booking.getFlight().getFlight_number()));
            document.add(new Paragraph("Route: " + booking.getFlight().getSource() + " to " + booking.getFlight().getDestination()));
            document.add(new Paragraph("Seat Numbers: " + booking.getSeatNumbers()));
            document.add(new Paragraph("Status: " + booking.getStatus()));
            document.close();
            return outputStream.toByteArray();
        } catch (DocumentException | java.io.IOException e) {
            throw new IllegalStateException("Unable to generate PDF");
        }
    }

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
