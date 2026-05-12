package com.edutech.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.edutech.entity.FlightSchedule;
import com.edutech.entity.Flights;
import com.edutech.entity.User;
import com.edutech.repository.FlightScheduleRepository;
import com.edutech.repository.FlightsRepository;
import com.edutech.repository.UserRepository;

@Service
public class FlightScheduleService {

    @Autowired
    private FlightScheduleRepository flightScheduleRepository;

    @Autowired
    private FlightsRepository flightsRepository;

    @Autowired
    private UserRepository userRepository;

    public FlightSchedule assignPilot(Long flightId, Long pilotId, LocalDate scheduledDate, String assignStatus) {
        Flights flight = flightsRepository.findById(flightId)
                .orElseThrow(() -> new IllegalStateException("Flight not found"));
        User pilot = userRepository.findById(pilotId)
                .orElseThrow(() -> new IllegalStateException("Pilot not found"));
        if (flightScheduleRepository.existsByPilotAndScheduledDate(pilot, scheduledDate)) {
            throw new IllegalStateException("Pilot already assigned on this date");
        }
        FlightSchedule schedule = new FlightSchedule();
        schedule.setFlight(flight);
        schedule.setPilot(pilot);
        schedule.setScheduledDate(scheduledDate);
        schedule.setAssignStatus(assignStatus);
        schedule.setStatus("PENDING");
        return flightScheduleRepository.save(schedule);
    }

    public List<FlightSchedule> getAllSchedules() {
        return flightScheduleRepository.findAll();
    }

    public List<User> getPilots() {
        return userRepository.findByRole(com.edutech.entity.Role.PILOT);
    }

    public List<FlightSchedule> getSchedulesForPilot(Long pilotId) {
        User pilot = userRepository.findById(pilotId)
                .orElseThrow(() -> new IllegalStateException("Pilot not found"));
        return flightScheduleRepository.findByPilot(pilot);
    }

    public FlightSchedule updateScheduleStatus(Long scheduleId, String status) {
        FlightSchedule schedule = flightScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalStateException("Schedule not found"));
        schedule.setStatus(status);
        return flightScheduleRepository.save(schedule);
    }
}

