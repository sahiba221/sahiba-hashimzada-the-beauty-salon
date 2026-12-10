package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReviewResponseDto>>> getAllReviews() {
        List<ReviewResponseDto> response = reviewService.getAllReviews();
        return ResponseEntity.ok(ApiResponse.success(response, "Reviews fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponseDto>> getReviewById(@PathVariable Long id) {
        ReviewResponseDto response = reviewService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Review fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponseDto>> createReview(@Valid @RequestBody ReviewRequestDto requestDto) {
        ReviewResponseDto response = reviewService.create(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Review created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReviewResponseDto>> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDto requestDto) {
        ReviewResponseDto response = reviewService.updateById(id, requestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Review updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id) {
        reviewService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully"));
    }
}