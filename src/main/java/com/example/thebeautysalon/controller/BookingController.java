package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.BookingRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.BookingResponseDto;
import com.example.thebeautysalon.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponseDto>>> getAllBookings() {
        List<BookingResponseDto> response = bookingService.getAllBookings();
        return ResponseEntity.ok(ApiResponse.success(response, "Bookings fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getBookingById(@PathVariable Long id) {
        BookingResponseDto response = bookingService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Booking fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponseDto>> createBooking(@Valid @RequestBody BookingRequestDto bookingRequestDto) {
        BookingResponseDto response = bookingService.create(bookingRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Booking created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponseDto>> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingRequestDto bookingRequestDto) {
        BookingResponseDto response = bookingService.updateById(id, bookingRequestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Booking updated successfully"));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<BookingResponseDto>> completeBooking(@PathVariable Long id) {
        BookingResponseDto response = bookingService.completeBooking(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Booking completed successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBooking(@PathVariable Long id) {
        bookingService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully"));
    }
}