package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.entity.ReviewEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {WorkScheduleMapper.class, ReviewMapper.class})public interface ReviewMapper {
    ReviewEntity toReviewEntity(ReviewRequestDto reviewRequestDto);
    @Mapping(source = "master.id", target = "masterId")
    @Mapping(source = "master.user.fullName", target = "masterName")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "userFullName")
    @Mapping(source = "booking.id", target = "bookingId")
    ReviewResponseDto toReviewResponseDto(ReviewEntity reviewEntity);
}
