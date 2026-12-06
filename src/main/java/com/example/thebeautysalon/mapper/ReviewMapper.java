package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.entity.ReviewEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel ="spring")
public interface ReviewMapper {
    ReviewEntity toReviewEntity(ReviewRequestDto reviewRequestDto);
    ReviewResponseDto toReviewResponseDto(ReviewEntity reviewEntity);
}
