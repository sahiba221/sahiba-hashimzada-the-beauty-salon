package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto;
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto;
import com.example.thebeautysalon.entity.WorkScheduleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WorkScheduleMapper {
    WorkScheduleEntity toWorkScheduleEntity(WorkScheduleRequestDto workScheduleRequestDto);
    @Mapping(source = "master.id", target = "masterId")
    WorkScheduleResponseDto toWorkScheduleResponseDto(WorkScheduleEntity workScheduleEntity);
}
