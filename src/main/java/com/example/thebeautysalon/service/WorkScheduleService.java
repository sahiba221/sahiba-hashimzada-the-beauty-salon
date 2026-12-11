package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto;
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto;
import com.example.thebeautysalon.entity.MasterEntity;
import com.example.thebeautysalon.entity.WorkScheduleEntity;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.WorkScheduleMapper;
import com.example.thebeautysalon.repository.MasterRepository;
import com.example.thebeautysalon.repository.WorkScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkScheduleService {
    private final WorkScheduleRepository workScheduleRepository;
    private final WorkScheduleMapper workScheduleMapper;
    private final MasterRepository masterRepository;

    public List<WorkScheduleResponseDto> findAllSchedules() {
        log.debug("Fetching all work schedules");
        List<WorkScheduleResponseDto> schedules = workScheduleRepository.findAll().stream()
                .map(workScheduleMapper::toWorkScheduleResponseDto).toList();
        log.debug("Fetched {} work schedules", schedules.size());
        return schedules;
    }

    public WorkScheduleResponseDto findById(Long id) {
        log.debug("Fetching work schedule with id: {}", id);
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Work schedule not found with id: {}", id);
                    return new ResourceNotFoundException("Work schedule not found with id: " + id);
                });
        return workScheduleMapper.toWorkScheduleResponseDto(schedule);
    }

    public WorkScheduleResponseDto create(WorkScheduleRequestDto workScheduleRequestDto) {
        log.info("Creating work schedule for masterId: {} on {}",
                workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek());

        MasterEntity master = masterRepository.findById(workScheduleRequestDto.getMasterId())
                .orElseThrow(() -> {
                    log.warn("Failed to create work schedule. Master not found with id: {}", workScheduleRequestDto.getMasterId());
                    return new ResourceNotFoundException("Master not found with id: " + workScheduleRequestDto.getMasterId());
                });

        if (workScheduleRepository.existsByMasterIdAndDayOfWeek(workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek())) {
            log.warn("Failed to create work schedule. Master id: {} already has a schedule for {}",
                    workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek());
            throw new AlreadyExistsException("This master already has a schedule for the selected day of the week.");
        }

        WorkScheduleEntity newWorkSchedule = workScheduleMapper.toWorkScheduleEntity(workScheduleRequestDto);

        if (Boolean.FALSE.equals(workScheduleRequestDto.getIsWorking())) {
            newWorkSchedule.setStartTime(null);
            newWorkSchedule.setEndTime(null);
        } else {
            if (workScheduleRequestDto.getStartTime() == null || workScheduleRequestDto.getEndTime() == null) {
                log.warn("Failed to create work schedule for masterId: {}. Start time or end time is missing for working day",
                        workScheduleRequestDto.getMasterId());
                throw new BadRequestException("Start time and end time must be provided for a working day.");
            }
            if (!workScheduleRequestDto.getStartTime().isBefore(workScheduleRequestDto.getEndTime())) {
                log.warn("Failed to create work schedule for masterId: {}. Start time {} is not before end time {}",
                        workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getStartTime(), workScheduleRequestDto.getEndTime());
                throw new BadRequestException("Start time must be before end time.");
            }
        }

        newWorkSchedule.setMaster(master);
        WorkScheduleEntity savedWorkSchedule = workScheduleRepository.save(newWorkSchedule);
        log.info("Successfully created work schedule with id: {} for masterId: {}", savedWorkSchedule.getId(), master.getId());
        return workScheduleMapper.toWorkScheduleResponseDto(savedWorkSchedule);
    }

    public WorkScheduleResponseDto updateById(Long id, WorkScheduleRequestDto workScheduleRequestDto) {
        log.info("Updating work schedule with id: {}", id);
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to update. Work schedule not found with id: {}", id);
                    return new ResourceNotFoundException("Work schedule not found with id: " + id);
                });

        boolean isMasterOrDayChanged = !schedule.getMaster().getId().equals(workScheduleRequestDto.getMasterId())
                || !schedule.getDayOfWeek().equals(workScheduleRequestDto.getDayOfWeek());

        if (isMasterOrDayChanged && workScheduleRepository.existsByMasterIdAndDayOfWeek(
                workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek())) {
            log.warn("Failed to update work schedule id: {}. Master id: {} already has a schedule for {}",
                    id, workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek());
            throw new AlreadyExistsException("This master already has a schedule for the selected day of the week.");
        }

        MasterEntity master = masterRepository.findById(workScheduleRequestDto.getMasterId())
                .orElseThrow(() -> {
                    log.warn("Failed to update work schedule id: {}. Master not found with id: {}", id, workScheduleRequestDto.getMasterId());
                    return new ResourceNotFoundException("Master not found with id: " + workScheduleRequestDto.getMasterId());
                });

        schedule.setMaster(master);
        schedule.setDayOfWeek(workScheduleRequestDto.getDayOfWeek());
        schedule.setIsWorking(workScheduleRequestDto.getIsWorking());

        if (Boolean.FALSE.equals(workScheduleRequestDto.getIsWorking())) {
            schedule.setStartTime(null);
            schedule.setEndTime(null);
        } else {
            if (workScheduleRequestDto.getStartTime() == null || workScheduleRequestDto.getEndTime() == null) {
                log.warn("Failed to update work schedule id: {}. Start time or end time is missing for working day", id);
                throw new BadRequestException("Start time and end time must be provided for a working day.");
            }
            if (!workScheduleRequestDto.getStartTime().isBefore(workScheduleRequestDto.getEndTime())) {
                log.warn("Failed to update work schedule id: {}. Start time {} is not before end time {}",
                        id, workScheduleRequestDto.getStartTime(), workScheduleRequestDto.getEndTime());
                throw new BadRequestException("Start time must be before end time.");
            }
            schedule.setStartTime(workScheduleRequestDto.getStartTime());
            schedule.setEndTime(workScheduleRequestDto.getEndTime());
        }

        WorkScheduleEntity updatedSchedule = workScheduleRepository.save(schedule);
        log.info("Successfully updated work schedule with id: {}", id);
        return workScheduleMapper.toWorkScheduleResponseDto(updatedSchedule);
    }

    public void deleteById(Long id) {
        log.info("Deleting work schedule with id: {}", id);
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to delete. Work schedule not found with id: {}", id);
                    return new ResourceNotFoundException("Work schedule not found with id: " + id);
                });
        workScheduleRepository.delete(schedule);
        log.info("Successfully deleted work schedule with id: {}", id);
    }
}