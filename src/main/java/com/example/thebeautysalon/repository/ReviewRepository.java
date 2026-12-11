package com.example.thebeautysalon.repository;

import com.example.thebeautysalon.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
    boolean existsByBookingId(Long bookingId);

    List<ReviewEntity> findByMasterId(Long masterId);
}
