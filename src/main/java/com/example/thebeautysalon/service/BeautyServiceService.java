package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.BeautyServiceRequestDto;
import com.example.thebeautysalon.dto.response.BeautyServiceResponseDto;
import com.example.thebeautysalon.dto.response.CategoryResponseDto;
import com.example.thebeautysalon.entity.BeautyServiceEntity;
import com.example.thebeautysalon.entity.CategoryEntity;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.BeautyServiceMapper;
import com.example.thebeautysalon.mapper.CategoryMapper;
import com.example.thebeautysalon.repository.BeautyServiceRepository;
import com.example.thebeautysalon.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BeautyServiceService {
    private final BeautyServiceRepository beautyServiceRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final BeautyServiceMapper beautyServiceMapper;

    public List<BeautyServiceResponseDto> getAllServices() {
        log.debug("Fetching all beauty services");
        List<BeautyServiceResponseDto> beautyServices = beautyServiceRepository
                .findAll().stream().map(beautyServiceMapper::toBeautyServiceResponseDto)
                .toList();
        log.debug("Fetched {} beauty services", beautyServices.size());
        return beautyServices;
    }

    public List<BeautyServiceResponseDto> getAllByCategoryId(Long categoryId) {
        log.debug("Fetching beauty services for categoryId: {}", categoryId);
        categoryRepository.findById(categoryId).orElseThrow(() -> {
            log.warn("Category not found with id: {}", categoryId);
            return new ResourceNotFoundException("Category not found with id: " + categoryId);
        });
        List<BeautyServiceResponseDto> services = beautyServiceRepository.findAllByCategoryId(categoryId)
                .stream().map(beautyServiceMapper::toBeautyServiceResponseDto).toList();
        log.debug("Fetched {} beauty services for categoryId: {}", services.size(), categoryId);
        return services;
    }

    public CategoryResponseDto findByIdCategory(Long id) {
        log.debug("Fetching category with id: {}", id);
        return categoryRepository.findById(id)
                .map(categoryMapper::toCategoryResponseDto).orElseThrow(() -> {
                    log.warn("Category not found with id: {}", id);
                    return new ResourceNotFoundException("Category not found with id: " + id);
                });
    }

    public BeautyServiceResponseDto findByIdBeautyService(Long id) {
        log.debug("Fetching beauty service with id: {}", id);
        return beautyServiceRepository
                .findById(id).map(beautyServiceMapper::toBeautyServiceResponseDto)
                .orElseThrow(() -> {
                    log.warn("Beauty service not found with id: {}", id);
                    return new ResourceNotFoundException("Beauty service not found with id: " + id);
                });
    }

    public BeautyServiceResponseDto create(BeautyServiceRequestDto beautyServiceRequestDto) {
        log.info("Creating beauty service with name: {} and categoryId: {}",
                beautyServiceRequestDto.getName(), beautyServiceRequestDto.getCategoryId());
        if (beautyServiceRepository.existsByNameIgnoreCase(beautyServiceRequestDto.getName())) {
            log.warn("Failed to create beauty service. Already exists with name: {}", beautyServiceRequestDto.getName());
            throw new AlreadyExistsException("Beauty service already exists with name: " + beautyServiceRequestDto.getName());
        }
        BeautyServiceEntity newBeautyService = beautyServiceMapper
                .toBeautyServiceEntity(beautyServiceRequestDto);

        CategoryEntity category = categoryRepository.findById(beautyServiceRequestDto.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Failed to create beauty service. Category not found with id: {}", beautyServiceRequestDto.getCategoryId());
                    return new ResourceNotFoundException("Category not found with id: " + beautyServiceRequestDto.getCategoryId());
                });

        newBeautyService.setCategory(category);
        BeautyServiceEntity savedBeautyService = beautyServiceRepository.save(newBeautyService);
        log.info("Successfully created beauty service with id: {} and name: {}",
                savedBeautyService.getId(), savedBeautyService.getName());
        return beautyServiceMapper.toBeautyServiceResponseDto(savedBeautyService);
    }

    public BeautyServiceResponseDto updateById(Long id, BeautyServiceRequestDto beautyServiceRequestDto) {
        log.info("Updating beauty service with id: {}", id);
        BeautyServiceEntity beautyService = beautyServiceRepository
                .findById(id).orElseThrow(() -> {
                    log.warn("Failed to update. Beauty service not found with id: {}", id);
                    return new ResourceNotFoundException("Beauty service not found with id: " + id);
                });

        if (!beautyServiceRequestDto.getName().equalsIgnoreCase(beautyService.getName())
                && beautyServiceRepository.existsByNameIgnoreCase(beautyServiceRequestDto.getName())) {
            log.warn("Failed to update beauty service with id: {}. Name already exists: {}", id, beautyServiceRequestDto.getName());
            throw new AlreadyExistsException("Beauty service already exists with name: " + beautyServiceRequestDto.getName());
        }

        CategoryEntity category = categoryRepository.findById(beautyServiceRequestDto.getCategoryId())
                .orElseThrow(() -> {
                    log.warn("Failed to update beauty service with id: {}. Category not found with id: {}", id, beautyServiceRequestDto.getCategoryId());
                    return new ResourceNotFoundException("Category not found with id: " + beautyServiceRequestDto.getCategoryId());
                });

        beautyService.setDescription(beautyServiceRequestDto.getDescription());
        beautyService.setPrice(beautyServiceRequestDto.getPrice());
        beautyService.setName(beautyServiceRequestDto.getName());
        beautyService.setDurationMinutes(beautyServiceRequestDto.getDurationMinutes());
        beautyService.setCategory(category);
        BeautyServiceEntity updatedBeautyService = beautyServiceRepository.save(beautyService);
        log.info("Successfully updated beauty service with id: {}", id);
        return beautyServiceMapper.toBeautyServiceResponseDto(updatedBeautyService);
    }

    public void deleteById(Long id) {
        log.info("Deleting beauty service with id: {}", id);
        BeautyServiceEntity beautyService = beautyServiceRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to delete. Beauty service not found with id: {}", id);
                    return new ResourceNotFoundException("Beauty service not found with id: " + id);
                });

        if (beautyService.getBookings() != null && !beautyService.getBookings().isEmpty()) {
            log.warn("Cannot delete beauty service with id: {} because it has bookings", id);
            throw new BadRequestException("Cannot delete beauty service because it has active bookings.");
        }
        beautyServiceRepository.deleteById(id);
        log.info("Successfully deleted beauty service with id: {}", id);
    }
}