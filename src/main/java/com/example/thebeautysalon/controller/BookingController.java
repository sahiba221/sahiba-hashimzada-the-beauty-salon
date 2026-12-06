package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.BookingRequestDto;
import com.example.thebeautysalon.dto.response.BookingResponseDto;
import com.example.thebeautysalon.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public List<BookingResponseDto> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public BookingResponseDto getBookingById(@PathVariable Long id) {
        return bookingService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponseDto createBooking(@Valid @RequestBody BookingRequestDto bookingRequestDto) {
        return bookingService.create(bookingRequestDto);
    }

    @PutMapping("/{id}")
    public BookingResponseDto updateBooking(
            @PathVariable Long id,
            @Valid
            @RequestBody BookingRequestDto bookingRequestDto) {
        return bookingService.updateById(id, bookingRequestDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBooking(@PathVariable Long id) {
        bookingService.deleteById(id);
    }
}