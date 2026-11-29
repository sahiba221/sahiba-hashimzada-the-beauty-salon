package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto;
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto;
import com.example.thebeautysalon.service.WorkScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/work-schedules")
public class WorkScheduleController {
    private final WorkScheduleService workScheduleService;

    @GetMapping
    public List<WorkScheduleResponseDto> findAllSchedules(){
        return workScheduleService.findAllSchedules();
    }

    @GetMapping("/{id}")
    public WorkScheduleResponseDto findById(@PathVariable Long id){
        return workScheduleService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkScheduleResponseDto create(@Valid @RequestBody WorkScheduleRequestDto workScheduleRequestDto){
        return workScheduleService.create(workScheduleRequestDto);
    }

    @PutMapping("/{id}")
    public WorkScheduleResponseDto updateById(@PathVariable Long id,@Valid @RequestBody WorkScheduleRequestDto workScheduleRequestDto){
        return workScheduleService.updateById(id, workScheduleRequestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id){
        workScheduleService.deleteById(id);
    }
    }
