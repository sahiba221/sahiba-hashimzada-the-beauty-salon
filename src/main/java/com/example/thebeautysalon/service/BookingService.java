package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.BookingRequestDto;
import com.example.thebeautysalon.dto.response.BookingResponseDto;
import com.example.thebeautysalon.entity.*;
import com.example.thebeautysalon.enums.EnumStatus;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.BookingMapper;
import com.example.thebeautysalon.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final MasterRepository masterRepository;
    private final UserRepository userRepository;
    private final BeautyServiceRepository beautyServiceRepository;
    private final WorkScheduleRepository workScheduleRepository;

    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toBookingResponseDto).toList();
    }

    public BookingResponseDto findById(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        return bookingMapper.toBookingResponseDto(booking);
    }

    public BookingResponseDto create(BookingRequestDto bookingRequestDto) {
        if (bookingRequestDto.getBookingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date cannot be in the past.");
        }
        if (!bookingRequestDto.getStartTime().isBefore(bookingRequestDto.getEndTime())) {
            throw new BadRequestException("Start time must be before end time.");
        }

        BookingEntity newBooking = bookingMapper.toBookingEntity(bookingRequestDto);
        MasterEntity master = masterRepository.findById(bookingRequestDto.getMasterId())
                .orElseThrow(() -> new ResourceNotFoundException("Master not found."));
        UserEntity user = userRepository.findById(bookingRequestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        BeautyServiceEntity beautyService = beautyServiceRepository.findById(bookingRequestDto.getBeautyServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Beauty service not found."));

        WorkScheduleEntity workSchedule = workScheduleRepository.findByMasterIdAndDayOfWeek(
                        bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek())
                .orElseThrow(() -> new BadRequestException("Master does not have a work schedule for this day."));

        if (Boolean.FALSE.equals(workSchedule.getIsWorking())) {
            throw new BadRequestException("Master is not working on the selected day.");
        }
        if (bookingRequestDto.getStartTime().isBefore(workSchedule.getStartTime())
                || bookingRequestDto.getEndTime().isAfter(workSchedule.getEndTime())) {
            throw new BadRequestException("The selected time is outside the master's working hours.");
        }

        List<BookingEntity> bookings = bookingRepository.findByMasterIdAndBookingDate(
                bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate());

        for (BookingEntity booking : bookings) {
            if (booking.getEnumStatus() == EnumStatus.CANCELLED) {
                continue;
            }
            if (bookingRequestDto.getStartTime().isBefore(booking.getEndTime())
                    && bookingRequestDto.getEndTime().isAfter(booking.getStartTime())) {
                throw new BadRequestException("The selected time overlaps with another booking.");
            }
        }

        newBooking.setMaster(master);
        newBooking.setBeautyService(beautyService);
        newBooking.setUser(user);
        newBooking.setStartTime(bookingRequestDto.getStartTime());
        newBooking.setEndTime(bookingRequestDto.getEndTime());
        newBooking.setBookingDate(bookingRequestDto.getBookingDate());
        newBooking.setPrice(bookingRequestDto.getPrice());
        newBooking.setEnumStatus(EnumStatus.PENDING);

        bookingRepository.save(newBooking);
        return bookingMapper.toBookingResponseDto(newBooking);
    }

    public BookingResponseDto updateById(Long id, BookingRequestDto bookingRequestDto) {
        if (bookingRequestDto.getBookingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date cannot be in the past.");
        }
        if (!bookingRequestDto.getStartTime().isBefore(bookingRequestDto.getEndTime())) {
            throw new BadRequestException("Start time must be before end time.");
        }

        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        MasterEntity master = masterRepository.findById(bookingRequestDto.getMasterId())
                .orElseThrow(() -> new ResourceNotFoundException("Master not found."));
        UserEntity user = userRepository.findById(bookingRequestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        BeautyServiceEntity beautyService = beautyServiceRepository.findById(bookingRequestDto.getBeautyServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Beauty service not found."));

        WorkScheduleEntity workSchedule = workScheduleRepository.findByMasterIdAndDayOfWeek(
                        bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek())
                .orElseThrow(() -> new BadRequestException("Master does not have a work schedule for this day."));

        if (Boolean.FALSE.equals(workSchedule.getIsWorking())) {
            throw new BadRequestException("Master is not working on the selected day.");
        }
        if (bookingRequestDto.getStartTime().isBefore(workSchedule.getStartTime())
                || bookingRequestDto.getEndTime().isAfter(workSchedule.getEndTime())) {
            throw new BadRequestException("The selected time is outside the master's working hours.");
        }

        List<BookingEntity> existingBookings = bookingRepository.findByMasterIdAndBookingDate(
                bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate());

        for (BookingEntity existing : existingBookings) {
            if (existing.getId().equals(booking.getId()) || existing.getEnumStatus() == EnumStatus.CANCELLED) {
                continue;
            }
            if (bookingRequestDto.getStartTime().isBefore(existing.getEndTime())
                    && bookingRequestDto.getEndTime().isAfter(existing.getStartTime())) {
                throw new BadRequestException("The selected time overlaps with another booking.");
            }
        }

        booking.setStartTime(bookingRequestDto.getStartTime());
        booking.setEndTime(bookingRequestDto.getEndTime());
        booking.setUser(user);
        booking.setMaster(master);
        booking.setBeautyService(beautyService);
        booking.setBookingDate(bookingRequestDto.getBookingDate());
        booking.setPrice(bookingRequestDto.getPrice());
        booking.setEnumStatus(EnumStatus.PENDING);

        BookingEntity updatedBooking = bookingRepository.save(booking);
        return bookingMapper.toBookingResponseDto(updatedBooking);
    }

    public BookingResponseDto completeBooking(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        booking.setEnumStatus(EnumStatus.COMPLETED);
        BookingEntity updatedBooking = bookingRepository.save(booking);
        return bookingMapper.toBookingResponseDto(updatedBooking);
    }

    public void deleteById(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        booking.setEnumStatus(EnumStatus.CANCELLED);
        bookingRepository.save(booking);
    }
}