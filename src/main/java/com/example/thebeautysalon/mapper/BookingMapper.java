package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.BookingRequestDto;
import com.example.thebeautysalon.dto.response.BookingResponseDto;
import com.example.thebeautysalon.entity.BookingEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel ="spring")
public interface BookingMapper {
    BookingEntity toBookingEntity(BookingRequestDto bookingRequestDto);
    BookingResponseDto toBookingResponseDto(BookingEntity booking);
}
