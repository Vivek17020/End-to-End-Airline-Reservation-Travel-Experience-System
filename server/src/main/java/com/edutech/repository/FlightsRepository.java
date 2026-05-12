package com.edutech.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.edutech.entity.Flights;

public interface FlightsRepository extends JpaRepository<Flights, Long> {

    List<Flights> findBySourceIgnoreCaseAndDestinationIgnoreCaseAndDepartureDate(String source,
            String destination, LocalDate departureDate);

    @Query("select distinct f.source from Flights f")
    List<String> findDistinctSources();

    @Query("select distinct f.destination from Flights f")
    List<String> findDistinctDestinations();
}

