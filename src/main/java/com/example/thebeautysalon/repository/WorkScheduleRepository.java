package com.example.thebeautysalon.repository;

import com.example.thebeautysalon.entity.WorkScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface WorkScheduleRepository extends JpaRepository<WorkScheduleEntity, Long> {
    WorkScheduleEntity findByMasterId(Long id);
    Boolean existsByMasterIdAndDayOfWeek(Long masterId, DayOfWeek dayOfWeek);
    Optional<WorkScheduleEntity> findByMasterIdAndDayOfWeek(Long masterId, DayOfWeek dayOfWeek);
}
