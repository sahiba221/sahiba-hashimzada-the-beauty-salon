package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto;
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto;
import com.example.thebeautysalon.entity.WorkScheduleEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WorkScheduleMapper {
    WorkScheduleEntity toWorkScheduleEntity(WorkScheduleRequestDto workScheduleRequestDto);
    WorkScheduleResponseDto toWorkScheduleResponseDto(WorkScheduleEntity workScheduleEntity);
}
