package com.edutech.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edutech.entity.Bookings;
import com.edutech.entity.User;

public interface BookingRepository extends JpaRepository<Bookings, Long> {

    List<Bookings> findByUser(User user);
}

