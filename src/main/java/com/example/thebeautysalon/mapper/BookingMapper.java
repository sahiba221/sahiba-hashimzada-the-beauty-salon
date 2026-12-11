package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.BookingRequestDto;
import com.example.thebeautysalon.dto.response.BookingResponseDto;
import com.example.thebeautysalon.entity.BookingEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel ="spring")
public interface BookingMapper {
    BookingEntity toBookingEntity(BookingRequestDto bookingRequestDto);
    @Mapping(source = "master.id", target = "masterId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "beautyService.id", target = "beautyServiceId")
    @Mapping(source = "enumStatus", target = "status")
    BookingResponseDto toBookingResponseDto(BookingEntity booking);
}
