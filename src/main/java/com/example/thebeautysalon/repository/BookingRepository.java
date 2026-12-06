package com.example.thebeautysalon.repository;

import com.example.thebeautysalon.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    List<BookingEntity> findByMasterIdAndBookingDate(Long masterId, LocalDate bookingDate);

    LocalTime startTime(LocalTime startTime);
}
