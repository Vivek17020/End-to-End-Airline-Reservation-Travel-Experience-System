package com.edutech.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.edutech.entity.FlightSchedule;
import com.edutech.entity.User;
import com.edutech.service.FlightScheduleService;
import com.edutech.service.UserService;

@RestController
@RequestMapping("/api/pilot/schedule")
public class FlightScheduleController {

    @Autowired
    private FlightScheduleService flightScheduleService;

    @Autowired
    private UserService userService;

    @PostMapping("/admin/assign-pilot")
    public ResponseEntity<FlightSchedule> assignPilot(@RequestParam Long flightId, @RequestParam Long pilotId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate scheduledDate,
            @RequestParam String assignStatus) {
        return ResponseEntity.ok(flightScheduleService.assignPilot(flightId, pilotId, scheduledDate, assignStatus));
    }

    @GetMapping
    public ResponseEntity<List<FlightSchedule>> getAllSchedules() {
        return ResponseEntity.ok(flightScheduleService.getAllSchedules());
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getPilots() {
        return ResponseEntity.ok(flightScheduleService.getPilots());
    }

    @GetMapping("/scheduleUser")
    public ResponseEntity<List<FlightSchedule>> getMySchedule(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.getUserByUsername(userDetails.getUsername());
        return ResponseEntity.ok(flightScheduleService.getSchedulesForPilot(user.getId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<FlightSchedule> updateScheduleStatus(@PathVariable Long id,
            @RequestBody FlightSchedule schedule) {
        return ResponseEntity.ok(flightScheduleService.updateScheduleStatus(id, schedule.getStatus()));
    }
}

