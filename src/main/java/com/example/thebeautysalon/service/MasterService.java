package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.MasterRequestDto;
import com.example.thebeautysalon.dto.response.MasterResponseDto;
import com.example.thebeautysalon.entity.CategoryEntity;
import com.example.thebeautysalon.entity.MasterEntity;
import com.example.thebeautysalon.entity.UserEntity;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.MasterMapper;
import com.example.thebeautysalon.repository.CategoryRepository;
import com.example.thebeautysalon.repository.MasterRepository;
import com.example.thebeautysalon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MasterService {
    private final MasterRepository masterRepository;
    private final MasterMapper masterMapper;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<MasterResponseDto> findAll() {
        log.debug("Fetching all masters");
        List<MasterResponseDto> masters = masterRepository.findAll().stream()
                .map(masterMapper::toMasterResponseDto).toList();
        log.debug("Fetched {} masters", masters.size());
        return masters;
    }

    public MasterResponseDto findById(Long id) {
        log.debug("Fetching master with id: {}", id);
        return masterRepository.findById(id).map(masterMapper::toMasterResponseDto)
                .orElseThrow(() -> {
                    log.warn("Master not found with id: {}", id);
                    return new ResourceNotFoundException("Master not found with id: " + id);
                });
    }

    public MasterResponseDto create(MasterRequestDto masterRequestDto) {
        log.info("Creating master for userId: {} and categoryId: {}",
                masterRequestDto.getUserId(), masterRequestDto.getCategoryId());
        MasterEntity newMaster = masterMapper.toMasterEntity(masterRequestDto);
        CategoryEntity category = categoryRepository.findById(masterRequestDto.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Failed to create master. Category not found with id: {}", masterRequestDto.getCategoryId());
                    return new ResourceNotFoundException("Category not found with id: " + masterRequestDto.getCategoryId());
                });
        UserEntity user = userRepository.findById(masterRequestDto.getUserId())
                .orElseThrow(() -> {
                    log.warn("Failed to create master. User not found with id: {}", masterRequestDto.getUserId());
                    return new ResourceNotFoundException("User not found with id: " + masterRequestDto.getUserId());
                });

        if (masterRepository.existsByUserId(user.getId())) {
            log.warn("Failed to create master. User with id: {} is already registered as a master", user.getId());
            throw new AlreadyExistsException("This user is already registered as a master.");
        }
        newMaster.setCategory(category);
        newMaster.setUser(user);
        newMaster.setExperienceYears(masterRequestDto.getExperienceYears());
        newMaster.setSpecialization(masterRequestDto.getSpecialization());
        newMaster.setRating(BigDecimal.valueOf(0));
        MasterEntity savedMaster = masterRepository.save(newMaster);
        log.info("Successfully created master with id: {} for userId: {}", savedMaster.getId(), user.getId());
        return masterMapper.toMasterResponseDto(savedMaster);
    }

    public MasterResponseDto updateById(Long id, MasterRequestDto masterRequestDto) {
        log.info("Updating master with id: {}", id);
        MasterEntity master = masterRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to update. Master not found with id: {}", id);
                    return new ResourceNotFoundException("Master not found with id: " + id);
                });
        CategoryEntity category = categoryRepository.findById(masterRequestDto.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Failed to update master id: {}. Category not found with id: {}", id, masterRequestDto.getCategoryId());
                    return new ResourceNotFoundException("Category not found with id: " + masterRequestDto.getCategoryId());
                });
        UserEntity user = userRepository.findById(masterRequestDto.getUserId())
                .orElseThrow(() -> {
                    log.warn("Failed to update master id: {}. User not found with id: {}", id, masterRequestDto.getUserId());
                    return new ResourceNotFoundException("User not found with id: " + masterRequestDto.getUserId());
                });

        if (!master.getUser().getId().equals(user.getId()) && masterRepository.existsByUserId(user.getId())) {
            log.warn("Failed to update master id: {}. User with id: {} is already registered as a master", id, user.getId());
            throw new AlreadyExistsException("This user is already registered as a master.");
        }

        master.setCategory(category);
        master.setUser(user);
        master.setSpecialization(masterRequestDto.getSpecialization());
        master.setExperienceYears(masterRequestDto.getExperienceYears());
        MasterEntity savedMaster = masterRepository.save(master);
        log.info("Successfully updated master with id: {}", id);
        return masterMapper.toMasterResponseDto(savedMaster);
    }

    public void deleteById(Long id) {
        log.info("Deleting master with id: {}", id);
        MasterEntity master = masterRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to delete. Master not found with id: {}", id);
                    return new ResourceNotFoundException("Master not found with id: " + id);
                });

        boolean hasBookings = master.getBookings() != null && !master.getBookings().isEmpty();
        boolean hasWorkSchedules = master.getWorkScheduleEntities() != null && !master.getWorkScheduleEntities().isEmpty();

        if (hasBookings || hasWorkSchedules) {
            log.warn("Cannot delete master with id: {} because they have active bookings or work schedules", id);
            throw new BadRequestException("Master cannot be deleted as they have active bookings or work schedules.");
        }
        masterRepository.deleteById(id);
        log.info("Successfully deleted master with id: {}", id);
    }

    public List<MasterResponseDto> getAllByCategoryId(Long categoryId) {
        log.debug("Fetching masters for categoryId: {}", categoryId);
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> {
                    log.warn("Category not found with id: {}", categoryId);
                    return new ResourceNotFoundException("Category not found with id: " + categoryId);
                });

        List<MasterResponseDto> mastersByCategoryId = masterRepository.findAllByCategoryId(categoryId)
                .stream().map(masterMapper::toMasterResponseDto).toList();

        log.debug("Fetched {} masters for categoryId: {}", mastersByCategoryId.size(), categoryId);
        return mastersByCategoryId;
    }
}