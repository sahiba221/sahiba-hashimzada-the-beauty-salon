package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.UserRequestDto;
import com.example.thebeautysalon.dto.response.UserResponseDto;
import com.example.thebeautysalon.entity.UserEntity;
import com.example.thebeautysalon.enums.EnumRole;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.UserMapper;
import com.example.thebeautysalon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserResponseDto> findAllUsers() {
        log.debug("Fetching all users");
        List<UserResponseDto> users = userRepository.findAll().stream()
                .map(userMapper::toUserResponseDto).toList();
        log.debug("Fetched {} users", users.size());
        return users;
    }

    public UserResponseDto findById(Long id) {
        log.debug("Fetching user with id: {}", id);
        UserEntity user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("User not found with id: {}", id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });
        return userMapper.toUserResponseDto(user);
    }

    public UserResponseDto create(UserRequestDto userRequestDto) {
        log.info("Creating new user with email: {}", userRequestDto.getEmail());
        if (userRepository.existsByEmail(userRequestDto.getEmail()) ||
                userRepository.existsByPhoneNumber(userRequestDto.getPhoneNumber())) {
            log.warn("Failed to create user. Email {} or phone number already exists", userRequestDto.getEmail());
            throw new AlreadyExistsException("User with this email or phone number already exists");
        }

        UserEntity newUser = userMapper.toUserEntity(userRequestDto);
        newUser.setEnumRole(EnumRole.ROLE_CLIENT);
        newUser.setBonusBalance(BigDecimal.ZERO);
        newUser.setIsActive(true);
        UserEntity savedUser = userRepository.save(newUser);
        log.info("Successfully created user with id: {}", savedUser.getId());
        return userMapper.toUserResponseDto(savedUser);
    }

    public UserResponseDto updateById(Long id, UserRequestDto userRequestDto) {
        log.info("Updating user with id: {}", id);
        UserEntity user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("Failed to update. User not found with id: {}", id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });

        if (!user.getEmail().equalsIgnoreCase(userRequestDto.getEmail())
                && userRepository.existsByEmail(userRequestDto.getEmail())) {
            log.warn("Failed to update user id: {}. Email already exists: {}", id, userRequestDto.getEmail());
            throw new AlreadyExistsException("Email already exists");
        }

        if (!user.getPhoneNumber().equalsIgnoreCase(userRequestDto.getPhoneNumber())
                && userRepository.existsByPhoneNumber(userRequestDto.getPhoneNumber())) {
            log.warn("Failed to update user id: {}. Phone number already exists", id);
            throw new AlreadyExistsException("Phone number already exists");
        }

        user.setPhoneNumber(userRequestDto.getPhoneNumber());
        user.setEmail(userRequestDto.getEmail());
        user.setFullName(userRequestDto.getFullName());
        UserEntity updatedUser = userRepository.save(user);
        log.info("Successfully updated user with id: {}", id);
        return userMapper.toUserResponseDto(updatedUser);
    }

    public void deactivateUser(Long id) {
        log.info("Deactivating user with id: {}", id);
        UserEntity user = userRepository.findById(id).orElseThrow(() -> {
            log.warn("Failed to deactivate. User not found with id: {}", id);
            return new ResourceNotFoundException("User not found with id: " + id);
        });

        if (Boolean.FALSE.equals(user.getIsActive())) {
            log.warn("Failed to deactivate. User with id: {} is already inactive", id);
            throw new BadRequestException("User is already inactive.");
        }

        user.setIsActive(false);
        userRepository.save(user);
        log.info("Successfully deactivated user with id: {}", id);
    }
}