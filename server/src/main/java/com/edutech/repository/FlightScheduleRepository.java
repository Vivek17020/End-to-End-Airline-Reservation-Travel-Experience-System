package com.edutech.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edutech.entity.FlightSchedule;
import com.edutech.entity.User;

public interface FlightScheduleRepository extends JpaRepository<FlightSchedule, Long> {

    List<FlightSchedule> findByPilot(User pilot);

    boolean existsByPilotAndScheduledDate(User pilot, LocalDate scheduledDate);
}

