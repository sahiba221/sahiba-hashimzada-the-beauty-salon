package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.MasterRequestDto;
import com.example.thebeautysalon.dto.response.MasterResponseDto;
import com.example.thebeautysalon.entity.MasterEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {WorkScheduleMapper.class, ReviewMapper.class})
public interface MasterMapper {
    MasterEntity toMasterEntity(MasterRequestDto masterRequestDto);
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "workScheduleEntities", target = "workSchedules")
    MasterResponseDto toMasterResponseDto(MasterEntity masterEntity);
}
