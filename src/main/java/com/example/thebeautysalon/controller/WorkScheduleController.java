package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto;
import com.example.thebeautysalon.service.WorkScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/work-schedules")
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkScheduleResponseDto>>> findAllSchedules() {
        List<WorkScheduleResponseDto> response = workScheduleService.findAllSchedules();
        return ResponseEntity.ok(ApiResponse.success(response, "Work schedules fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkScheduleResponseDto>> findById(@PathVariable Long id) {
        WorkScheduleResponseDto response = workScheduleService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Work schedule fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkScheduleResponseDto>> create(@Valid @RequestBody WorkScheduleRequestDto workScheduleRequestDto) {
        WorkScheduleResponseDto response = workScheduleService.create(workScheduleRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Work schedule created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkScheduleResponseDto>> updateById(@PathVariable Long id,
                                                                           @Valid @RequestBody WorkScheduleRequestDto workScheduleRequestDto) {
        WorkScheduleResponseDto response = workScheduleService.updateById(id, workScheduleRequestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Work schedule updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        workScheduleService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Work schedule deleted successfully"));
    }
}