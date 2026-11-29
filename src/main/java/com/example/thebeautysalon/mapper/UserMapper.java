package com.example.thebeautysalon.mapper;

import com.example.thebeautysalon.dto.request.UserRequestDto;
import com.example.thebeautysalon.dto.response.UserResponseDto;
import com.example.thebeautysalon.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserEntity toUserEntity(UserRequestDto userRequestDto);
    UserResponseDto toUserResponseDto(UserEntity userEntity);
}
