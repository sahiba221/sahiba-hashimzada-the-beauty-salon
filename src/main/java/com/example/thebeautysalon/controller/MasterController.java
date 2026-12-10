package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.MasterRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.MasterResponseDto;
import com.example.thebeautysalon.service.MasterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class MasterController {

    private final MasterService masterService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MasterResponseDto>>> findAll() {
        List<MasterResponseDto> response = masterService.findAll();
        return ResponseEntity.ok(ApiResponse.success(response, "Masters fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MasterResponseDto>> findById(@PathVariable Long id) {
        MasterResponseDto response = masterService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Master fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MasterResponseDto>> create(@Valid @RequestBody MasterRequestDto masterRequestDto) {
        MasterResponseDto response = masterService.create(masterRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Master created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MasterResponseDto>> updateById(@PathVariable Long id,
                                                                     @Valid @RequestBody MasterRequestDto masterRequestDto) {
        MasterResponseDto response = masterService.updateById(id, masterRequestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Master updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        masterService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Master deleted successfully"));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<MasterResponseDto>>> getAllByCategoryId(@PathVariable Long categoryId) {
        List<MasterResponseDto> response = masterService.getAllByCategoryId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(response, "Masters fetched successfully"));
    }
}