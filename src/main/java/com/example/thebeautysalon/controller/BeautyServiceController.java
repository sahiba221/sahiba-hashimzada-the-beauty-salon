package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.BeautyServiceRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.BeautyServiceResponseDto;
import com.example.thebeautysalon.service.BeautyServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beauty-services")
@RequiredArgsConstructor
public class BeautyServiceController {

    private final BeautyServiceService beautyServiceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BeautyServiceResponseDto>>> getAll() {
        List<BeautyServiceResponseDto> response = beautyServiceService.getAllServices();
        return ResponseEntity.ok(ApiResponse.success(response, "Beauty services fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BeautyServiceResponseDto>> getById(@PathVariable Long id) {
        BeautyServiceResponseDto response = beautyServiceService.findByIdBeautyService(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Beauty service fetched successfully"));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<BeautyServiceResponseDto>>> getAllByCategoryId(@PathVariable Long categoryId) {
        List<BeautyServiceResponseDto> response = beautyServiceService.getAllByCategoryId(categoryId);
        return ResponseEntity.ok(ApiResponse.success(response, "Beauty services fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BeautyServiceResponseDto>> create(@Valid @RequestBody BeautyServiceRequestDto beautyServiceRequestDto) {
        BeautyServiceResponseDto response = beautyServiceService.create(beautyServiceRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Beauty service created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BeautyServiceResponseDto>> updateById(@PathVariable Long id,
                                                                            @Valid @RequestBody BeautyServiceRequestDto beautyServiceRequestDto) {
        BeautyServiceResponseDto response = beautyServiceService.updateById(id, beautyServiceRequestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Beauty service updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        beautyServiceService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Beauty service deleted successfully"));
    }
}