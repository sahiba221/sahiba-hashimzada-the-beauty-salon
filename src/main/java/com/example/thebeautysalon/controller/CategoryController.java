package com.example.thebeautysalon.controller;

import com.example.thebeautysalon.dto.request.CategoryRequestDto;
import com.example.thebeautysalon.dto.response.ApiResponse;
import com.example.thebeautysalon.dto.response.CategoryResponseDto;
import com.example.thebeautysalon.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponseDto>>> getAll() {
        List<CategoryResponseDto> response = categoryService.getAll();
        return ResponseEntity.ok(ApiResponse.success(response, "Categories fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDto>> getById(@PathVariable Long id) {
        CategoryResponseDto response = categoryService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Category fetched successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponseDto>> create(@Valid @RequestBody CategoryRequestDto categoryRequestDto) {
        CategoryResponseDto response = categoryService.create(categoryRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Category created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponseDto>> updateById(@PathVariable Long id,
                                                                       @Valid @RequestBody CategoryRequestDto categoryRequestDto) {
        CategoryResponseDto response = categoryService.updateById(id, categoryRequestDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Category updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteById(@PathVariable Long id) {
        categoryService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CategoryResponseDto>>> searchByName(@RequestParam String name) {
        List<CategoryResponseDto> response = categoryService.searchByName(name);
        return ResponseEntity.ok(ApiResponse.success(response, "Categories fetched successfully"));
    }
}