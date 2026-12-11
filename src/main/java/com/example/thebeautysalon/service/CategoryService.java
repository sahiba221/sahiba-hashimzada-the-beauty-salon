package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.CategoryRequestDto;
import com.example.thebeautysalon.dto.response.CategoryResponseDto;
import com.example.thebeautysalon.entity.CategoryEntity;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.CategoryMapper;
import com.example.thebeautysalon.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryResponseDto> getAll() {
        log.debug("Fetching all categories");
        List<CategoryResponseDto> categories = categoryRepository.findAll().stream()
                .map(categoryMapper::toCategoryResponseDto).toList();
        log.debug("Fetched {} categories", categories.size());
        return categories;
    }

    public CategoryResponseDto getById(Long id) {
        log.debug("Fetching category with id: {}", id);
        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Category not found with id: {}", id);
                    return new ResourceNotFoundException("Category not found with id: " + id);
                });
        return categoryMapper.toCategoryResponseDto(category);
    }

    public CategoryResponseDto create(CategoryRequestDto categoryRequestDto) {
        log.info("Creating category with name: {}", categoryRequestDto.getName());
        if (categoryRepository.existsByNameIgnoreCase(categoryRequestDto.getName())) {
            log.warn("Failed to create category. Already exists with name: {}", categoryRequestDto.getName());
            throw new AlreadyExistsException("Category with name: " + categoryRequestDto.getName() + " already exists.");
        }
        CategoryEntity category = categoryMapper.toCategoryEntity(categoryRequestDto);
        CategoryEntity savedCategory = categoryRepository.save(category);
        log.info("Successfully created category with id: {} and name: {}",
                savedCategory.getId(), savedCategory.getName());
        return categoryMapper.toCategoryResponseDto(savedCategory);
    }

    public CategoryResponseDto updateById(Long id, CategoryRequestDto categoryRequestDto) {
        log.info("Updating category with id: {}", id);
        CategoryEntity existingCategory = categoryRepository.findById(id).orElseThrow(() -> {
            log.warn("Failed to update. Category not found with id: {}", id);
            return new ResourceNotFoundException("Category not found with id: " + id);
        });

        if (!categoryRequestDto.getName().equalsIgnoreCase(existingCategory.getName())
                && categoryRepository.existsByNameIgnoreCase(categoryRequestDto.getName())) {
            log.warn("Failed to update category id: {}. Name already exists: {}", id, categoryRequestDto.getName());
            throw new AlreadyExistsException("Category with name " + categoryRequestDto.getName() + " already exists.");
        }

        existingCategory.setName(categoryRequestDto.getName());
        existingCategory.setDescription(categoryRequestDto.getDescription());
        CategoryEntity updatedCategory = categoryRepository.save(existingCategory);
        log.info("Successfully updated category with id: {}", id);
        return categoryMapper.toCategoryResponseDto(updatedCategory);
    }

    public void deleteById(Long id) {
        log.info("Deleting category with id: {}", id);
        CategoryEntity existingCategory = categoryRepository.findById(id).orElseThrow(() -> {
            log.warn("Failed to delete. Category not found with id: {}", id);
            return new ResourceNotFoundException("Category not found with id: " + id);
        });

        boolean hasServices = existingCategory.getBeautyServiceEntities() != null
                && !existingCategory.getBeautyServiceEntities().isEmpty();
        boolean hasMasters = existingCategory.getMasters() != null
                && !existingCategory.getMasters().isEmpty();

        if (hasServices || hasMasters) {
            log.warn("Cannot delete category with id: {} because it contains active masters or services", id);
            throw new BadRequestException("Category cannot be deleted as it contains active masters or services.");
        }
        categoryRepository.deleteById(id);
        log.info("Successfully deleted category with id: {}", id);
    }

    public List<CategoryResponseDto> searchByName(String name) {
        log.debug("Searching categories by name: {}", name);
        if (name == null || name.isBlank()) {
            log.warn("Failed to search categories. Search name is null or blank");
            throw new BadRequestException("Search name cannot be null or blank.");
        }
        String trimmedName = name.trim();
        List<CategoryResponseDto> categories = categoryRepository
                .findByNameContainingIgnoreCase(trimmedName).stream()
                .map(categoryMapper::toCategoryResponseDto).toList();
        log.debug("Found {} categories matching name: {}", categories.size(), trimmedName);
        return categories;
    }
}