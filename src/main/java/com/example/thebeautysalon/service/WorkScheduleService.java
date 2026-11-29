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
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkScheduleService {
    private final WorkScheduleRepository workScheduleRepository;
    private final WorkScheduleMapper workScheduleMapper;
    private final MasterRepository masterRepository;

    public List<WorkScheduleResponseDto> findAllSchedules(){
        List<WorkScheduleResponseDto> schedules = workScheduleRepository.findAll().stream()
                .map(workScheduleMapper::toWorkScheduleResponseDto).toList();
        return schedules;
    }

    public WorkScheduleResponseDto findById(Long id){
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work schedule not found with id: " + id));
        return workScheduleMapper.toWorkScheduleResponseDto(schedule);
    }

    public WorkScheduleResponseDto create(WorkScheduleRequestDto workScheduleRequestDto){
        WorkScheduleEntity newWorkSchedule = workScheduleMapper.toWorkScheduleEntity(workScheduleRequestDto);

        MasterEntity master = masterRepository.findById(workScheduleRequestDto.getMasterId())
                .orElseThrow(()-> new ResourceNotFoundException("Master not found with id: " + workScheduleRequestDto.getMasterId()));

        if(workScheduleRepository.existsByMasterIdAndDayOfWeek(workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek())){
            throw new AlreadyExistsException("This master already has a schedule for the selected day of the week.");
        }

        if(Boolean.FALSE.equals(workScheduleRequestDto.getIsWorking())){
            newWorkSchedule.setStartTime(null);
            newWorkSchedule.setEndTime(null);
        } else if(workScheduleRequestDto.getStartTime() == null || workScheduleRequestDto.getEndTime() == null){
            throw new BadRequestException("Start time and end time must be provided for a working day.");
        }

        newWorkSchedule.setMaster(master);
        workScheduleRepository.save(newWorkSchedule);
        return workScheduleMapper.toWorkScheduleResponseDto(newWorkSchedule);
    }

    public WorkScheduleResponseDto updateById(Long id, WorkScheduleRequestDto workScheduleRequestDto){
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work schedule not found with id: " + id));

        if(workScheduleRepository.existsByMasterIdAndDayOfWeek(workScheduleRequestDto.getMasterId(), workScheduleRequestDto.getDayOfWeek()) &&
                !schedule.getDayOfWeek().equals(workScheduleRequestDto.getDayOfWeek())){
            throw new AlreadyExistsException("This master already has a schedule for the selected day of the week.");
        }

        MasterEntity master = masterRepository.findById(workScheduleRequestDto.getMasterId())
                .orElseThrow(() -> new ResourceNotFoundException("Master not found with id: " + workScheduleRequestDto.getMasterId()));

        schedule.setMaster(master);
        schedule.setDayOfWeek(workScheduleRequestDto.getDayOfWeek());
        schedule.setIsWorking(workScheduleRequestDto.getIsWorking());

        if(Boolean.FALSE.equals(workScheduleRequestDto.getIsWorking())){
            schedule.setStartTime(null);
            schedule.setEndTime(null);
        } else {
            if(workScheduleRequestDto.getStartTime() == null || workScheduleRequestDto.getEndTime() == null){
                throw new BadRequestException("Start time and end time must be provided for a working day.");
            }
            schedule.setStartTime(workScheduleRequestDto.getStartTime());
            schedule.setEndTime(workScheduleRequestDto.getEndTime());
        }

        workScheduleRepository.save(schedule);
        return workScheduleMapper.toWorkScheduleResponseDto(schedule);
    }

    public void deleteById(Long id){
        WorkScheduleEntity schedule = workScheduleRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Work schedule not found with id: " + id));
        workScheduleRepository.deleteById(id);
    }
}