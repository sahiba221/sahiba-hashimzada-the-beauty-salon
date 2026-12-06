package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public List<ReviewResponseDto> getAllReviews() {
        return reviewService.getAllReviews();
    }

    @GetMapping("/{id}")
    public ReviewResponseDto getReviewById(@PathVariable Long id) {
        return reviewService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponseDto createReview(@Valid @RequestBody ReviewRequestDto requestDto) {
        return reviewService.create(requestDto);
    }

    @PutMapping("/{id}")
    public ReviewResponseDto updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDto requestDto) {
        return reviewService.updateById(id, requestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        reviewService.deleteById(id);
    }
}