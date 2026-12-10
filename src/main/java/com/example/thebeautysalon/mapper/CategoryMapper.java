package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.CategoryRequestDto;
import com.example.thebeautysalon.dto.response.CategoryResponseDto;
import com.example.thebeautysalon.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {BeautyServiceMapper.class})
public interface CategoryMapper {
    CategoryEntity toCategoryEntity(CategoryRequestDto categoryRequestDto);
    @Mapping(source = "beautyServiceEntities", target = "beautyServices")
    CategoryResponseDto toCategoryResponseDto(CategoryEntity categoryEntity);
}
