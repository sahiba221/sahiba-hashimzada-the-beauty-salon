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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Slf4j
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
        log.debug("Fetching all bookings");
        List<BookingResponseDto> bookings = bookingRepository.findAll().stream()
                .map(bookingMapper::toBookingResponseDto).toList();
        log.debug("Fetched {} bookings", bookings.size());
        return bookings;
    }

    public BookingResponseDto findById(Long id) {
        log.debug("Fetching booking with id: {}", id);
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new ResourceNotFoundException("Booking not found.");
                });
        return bookingMapper.toBookingResponseDto(booking);
    }

    public BookingResponseDto create(BookingRequestDto bookingRequestDto) {
        log.info("Creating booking for userId: {}, masterId: {}, beautyServiceId: {}, date: {}",
                bookingRequestDto.getUserId(), bookingRequestDto.getMasterId(),
                bookingRequestDto.getBeautyServiceId(), bookingRequestDto.getBookingDate());

        if (bookingRequestDto.getBookingDate().isBefore(LocalDate.now())
                || (bookingRequestDto.getBookingDate().isEqual(LocalDate.now())
                && bookingRequestDto.getStartTime().isBefore(LocalTime.now()))) {
            log.warn("Failed to create booking. Date/time {} {} is in the past",
                    bookingRequestDto.getBookingDate(), bookingRequestDto.getStartTime());
            throw new BadRequestException("Booking date and time cannot be in the past.");
        }
        if (!bookingRequestDto.getStartTime().isBefore(bookingRequestDto.getEndTime())) {
            log.warn("Failed to create booking. Start time {} is not before end time {}",
                    bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime());
            throw new BadRequestException("Start time must be before end time.");
        }

        BookingEntity newBooking = bookingMapper.toBookingEntity(bookingRequestDto);
        MasterEntity master = masterRepository.findById(bookingRequestDto.getMasterId())
                .orElseThrow(() -> {
                    log.warn("Failed to create booking. Master not found with id: {}", bookingRequestDto.getMasterId());
                    return new ResourceNotFoundException("Master not found.");
                });
        UserEntity user = userRepository.findById(bookingRequestDto.getUserId())
                .orElseThrow(() -> {
                    log.warn("Failed to create booking. User not found with id: {}", bookingRequestDto.getUserId());
                    return new ResourceNotFoundException("User not found.");
                });
        BeautyServiceEntity beautyService = beautyServiceRepository.findById(bookingRequestDto.getBeautyServiceId())
                .orElseThrow(() -> {
                    log.warn("Failed to create booking. Beauty service not found with id: {}", bookingRequestDto.getBeautyServiceId());
                    return new ResourceNotFoundException("Beauty service not found.");
                });

        WorkScheduleEntity workSchedule = workScheduleRepository.findByMasterIdAndDayOfWeek(
                        bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek())
                .orElseThrow(() -> {
                    log.warn("Failed to create booking. Master with id: {} has no work schedule for {}",
                            bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek());
                    return new BadRequestException("Master does not have a work schedule for this day.");
                });

        if (Boolean.FALSE.equals(workSchedule.getIsWorking())) {
            log.warn("Failed to create booking. Master with id: {} is not working on {}",
                    bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek());
            throw new BadRequestException("Master is not working on the selected day.");
        }
        if (bookingRequestDto.getStartTime().isBefore(workSchedule.getStartTime())
                || bookingRequestDto.getEndTime().isAfter(workSchedule.getEndTime())) {
            log.warn("Failed to create booking. Selected time {}-{} is outside master's working hours {}-{}",
                    bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime(),
                    workSchedule.getStartTime(), workSchedule.getEndTime());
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
                log.warn("Failed to create booking. Time {}-{} overlaps with existing booking id: {}",
                        bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime(), booking.getId());
                throw new BadRequestException("The selected time overlaps with another booking.");
            }
        }

        newBooking.setMaster(master);
        newBooking.setBeautyService(beautyService);
        newBooking.setUser(user);
        newBooking.setStartTime(bookingRequestDto.getStartTime());
        newBooking.setEndTime(bookingRequestDto.getEndTime());
        newBooking.setBookingDate(bookingRequestDto.getBookingDate());
        newBooking.setPrice(beautyService.getPrice());
        newBooking.setEnumStatus(EnumStatus.PENDING);

        BookingEntity savedBooking = bookingRepository.save(newBooking);
        log.info("Successfully created booking with id: {} for userId: {} and masterId: {}",
                savedBooking.getId(), user.getId(), master.getId());
        return bookingMapper.toBookingResponseDto(savedBooking);
    }

    public BookingResponseDto updateById(Long id, BookingRequestDto bookingRequestDto) {
        log.info("Updating booking with id: {}", id);

        if (bookingRequestDto.getBookingDate().isBefore(LocalDate.now())
                || (bookingRequestDto.getBookingDate().isEqual(LocalDate.now())
                && bookingRequestDto.getStartTime().isBefore(LocalTime.now()))) {
            log.warn("Failed to update booking id: {}. Date/time {} {} is in the past",
                    id, bookingRequestDto.getBookingDate(), bookingRequestDto.getStartTime());
            throw new BadRequestException("Booking date and time cannot be in the past.");
        }
        if (!bookingRequestDto.getStartTime().isBefore(bookingRequestDto.getEndTime())) {
            log.warn("Failed to update booking id: {}. Start time {} is not before end time {}",
                    id, bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime());
            throw new BadRequestException("Start time must be before end time.");
        }

        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to update. Booking not found with id: {}", id);
                    return new ResourceNotFoundException("Booking not found.");
                });

        if (booking.getEnumStatus() == EnumStatus.COMPLETED || booking.getEnumStatus() == EnumStatus.CANCELLED) {
            log.warn("Failed to update booking id: {}. Cannot update booking with status: {}", id, booking.getEnumStatus());
            throw new BadRequestException("Cannot update a completed or cancelled booking.");
        }

        MasterEntity master = masterRepository.findById(bookingRequestDto.getMasterId())
                .orElseThrow(() -> {
                    log.warn("Failed to update booking id: {}. Master not found with id: {}", id, bookingRequestDto.getMasterId());
                    return new ResourceNotFoundException("Master not found.");
                });
        UserEntity user = userRepository.findById(bookingRequestDto.getUserId())
                .orElseThrow(() -> {
                    log.warn("Failed to update booking id: {}. User not found with id: {}", id, bookingRequestDto.getUserId());
                    return new ResourceNotFoundException("User not found.");
                });
        BeautyServiceEntity beautyService = beautyServiceRepository.findById(bookingRequestDto.getBeautyServiceId())
                .orElseThrow(() -> {
                    log.warn("Failed to update booking id: {}. Beauty service not found with id: {}", id, bookingRequestDto.getBeautyServiceId());
                    return new ResourceNotFoundException("Beauty service not found.");
                });

        WorkScheduleEntity workSchedule = workScheduleRepository.findByMasterIdAndDayOfWeek(
                        bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek())
                .orElseThrow(() -> {
                    log.warn("Failed to update booking id: {}. Master with id: {} has no work schedule for {}",
                            id, bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek());
                    return new BadRequestException("Master does not have a work schedule for this day.");
                });

        if (Boolean.FALSE.equals(workSchedule.getIsWorking())) {
            log.warn("Failed to update booking id: {}. Master with id: {} is not working on {}",
                    id, bookingRequestDto.getMasterId(), bookingRequestDto.getBookingDate().getDayOfWeek());
            throw new BadRequestException("Master is not working on the selected day.");
        }
        if (bookingRequestDto.getStartTime().isBefore(workSchedule.getStartTime())
                || bookingRequestDto.getEndTime().isAfter(workSchedule.getEndTime())) {
            log.warn("Failed to update booking id: {}. Selected time {}-{} is outside master's working hours {}-{}",
                    id, bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime(),
                    workSchedule.getStartTime(), workSchedule.getEndTime());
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
                log.warn("Failed to update booking id: {}. Time {}-{} overlaps with existing booking id: {}",
                        id, bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime(), existing.getId());
                throw new BadRequestException("The selected time overlaps with another booking.");
            }
        }

        booking.setStartTime(bookingRequestDto.getStartTime());
        booking.setEndTime(bookingRequestDto.getEndTime());
        booking.setUser(user);
        booking.setMaster(master);
        booking.setBeautyService(beautyService);
        booking.setBookingDate(bookingRequestDto.getBookingDate());
        booking.setPrice(beautyService.getPrice());
        booking.setEnumStatus(EnumStatus.PENDING);

        BookingEntity updatedBooking = bookingRepository.save(booking);
        log.info("Successfully updated booking with id: {}", id);
        return bookingMapper.toBookingResponseDto(updatedBooking);
    }

    public BookingResponseDto completeBooking(Long id) {
        log.info("Completing booking with id: {}", id);
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to complete. Booking not found with id: {}", id);
                    return new ResourceNotFoundException("Booking not found.");
                });

        if (booking.getEnumStatus() == EnumStatus.CANCELLED) {
            log.warn("Failed to complete booking id: {}. Booking is already cancelled", id);
            throw new BadRequestException("Cannot complete a cancelled booking.");
        }
        if (booking.getEnumStatus() == EnumStatus.COMPLETED) {
            log.warn("Failed to complete booking id: {}. Booking is already completed", id);
            throw new BadRequestException("Booking is already completed.");
        }

        booking.setEnumStatus(EnumStatus.COMPLETED);
        BookingEntity updatedBooking = bookingRepository.save(booking);
        log.info("Successfully completed booking with id: {}", id);
        return bookingMapper.toBookingResponseDto(updatedBooking);
    }

    public void deleteById(Long id) {
        log.info("Cancelling booking with id: {}", id);
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to cancel. Booking not found with id: {}", id);
                    return new ResourceNotFoundException("Booking not found.");
                });

        if (booking.getEnumStatus() == EnumStatus.COMPLETED) {
            log.warn("Failed to cancel booking id: {}. Cannot cancel a completed booking", id);
            throw new BadRequestException("Cannot cancel a completed booking.");
        }
        if (booking.getEnumStatus() == EnumStatus.CANCELLED) {
            log.warn("Failed to cancel booking id: {}. Booking is already cancelled", id);
            throw new BadRequestException("Booking is already cancelled.");
        }

        booking.setEnumStatus(EnumStatus.CANCELLED);
        bookingRepository.save(booking);
        log.info("Successfully cancelled booking with id: {}", id);
    }
}