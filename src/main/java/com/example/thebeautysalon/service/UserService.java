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
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserResponseDto> findAllUsers(){
        List<UserResponseDto> users = userRepository.findAll().stream()
                .map(userMapper::toUserResponseDto).toList();
        return users;
    }

    public UserResponseDto findById(Long id){
        UserEntity user = userRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found with id: " + id));
        return userMapper.toUserResponseDto(user);
    }

    public UserResponseDto create(UserRequestDto userRequestDto){
        UserEntity newUser = userMapper.toUserEntity(userRequestDto);
        if(userRepository.existsByEmail(userRequestDto.getEmail())||
                userRepository.existsByPhoneNumber(userRequestDto.getPhoneNumber())){
            throw new BadRequestException("User with this email or phone number already exists");
        }
//        newUser.setFullName(userRequestDto.getFullName());
//        newUser.setEmail(userRequestDto.getEmail());
//        newUser.setPassword(userRequestDto.getPassword());
//        newUser.setPhoneNumber(userRequestDto.getPhoneNumber());

        newUser.setEnumRole(EnumRole.ROLE_CLIENT);
        newUser.setBonusBalance(BigDecimal.ZERO);
        newUser.setIsActive(true);
        UserEntity savedUser = userRepository.save(newUser);
        return userMapper.toUserResponseDto(savedUser);
    }

    public UserResponseDto updateById(Long id, UserRequestDto userRequestDto){
        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if(userRepository.existsByEmail(userRequestDto.getEmail()) && !user.getEmail().equalsIgnoreCase(userRequestDto.getEmail())){
            throw new AlreadyExistsException("Email already exists");
        }

        if(userRepository.existsByPhoneNumber(userRequestDto.getPhoneNumber()) && !user.getPhoneNumber().equalsIgnoreCase(userRequestDto.getPhoneNumber())){
            throw new AlreadyExistsException("Phone number already exists");
        }

        user.setPhoneNumber(userRequestDto.getPhoneNumber());
//        user.setPassword(userRequestDto.getPassword());
        user.setEmail(userRequestDto.getEmail());
        user.setFullName(userRequestDto.getFullName());
        UserEntity updatedUser = userRepository.save(user);
        return userMapper.toUserResponseDto(updatedUser);
    }

//    public void deleteById(Long id){
//        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
//        if(!user.getBookings().isEmpty() || !user.getReviews().isEmpty()){
//            throw new BadRequestException("Cannot delete user with existing bookings or reviews");
//        }
//        userRepository.deleteById(id);
//    }

    public void deactivateUser(Long id){
        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setIsActive(false);
        userRepository.save(user);
    }

}