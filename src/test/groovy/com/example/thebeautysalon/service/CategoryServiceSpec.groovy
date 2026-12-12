package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.CategoryRequestDto
import com.example.thebeautysalon.dto.response.CategoryResponseDto
import com.example.thebeautysalon.entity.BeautyServiceEntity
import com.example.thebeautysalon.entity.CategoryEntity
import com.example.thebeautysalon.entity.MasterEntity
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.CategoryMapper
import com.example.thebeautysalon.repository.CategoryRepository
import spock.lang.Specification

class CategoryServiceSpec extends Specification {

    CategoryRepository categoryRepository = Mock()
    CategoryMapper categoryMapper = Mock()

    CategoryService categoryService = new CategoryService(
            categoryRepository,
            categoryMapper
    )

    // getAll

    def "getAll should return all categories"() {
        given:
        def entity = new CategoryEntity(id: 1L, name: "Hair")
        def responseDto = new CategoryResponseDto(id: 1L, name: "Hair")

        categoryRepository.findAll() >> [entity]
        categoryMapper.toCategoryResponseDto(entity) >> responseDto

        when:
        def result = categoryService.getAll()

        then:
        result.size() == 1
        result[0].name == "Hair"
    }

    // getById

    def "getById should return category when found"() {
        given:
        def entity = new CategoryEntity(id: 1L, name: "Hair")
        def responseDto = new CategoryResponseDto(id: 1L, name: "Hair")

        categoryRepository.findById(1L) >> Optional.of(entity)
        categoryMapper.toCategoryResponseDto(entity) >> responseDto

        when:
        def result = categoryService.getById(1L)

        then:
        result.id == 1L
        result.name == "Hair"
    }

    def "getById should throw ResourceNotFoundException when not found"() {
        given:
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        categoryService.getById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save and return category"() {
        given:
        def requestDto = new CategoryRequestDto(name: "Nails", description: "Nail care")
        def entity = new CategoryEntity(name: "Nails", description: "Nail care")
        def savedEntity = new CategoryEntity(id: 1L, name: "Nails", description: "Nail care")
        def responseDto = new CategoryResponseDto(id: 1L, name: "Nails")

        categoryRepository.existsByNameIgnoreCase("Nails") >> false
        categoryMapper.toCategoryEntity(requestDto) >> entity
        categoryRepository.save(entity) >> savedEntity
        categoryMapper.toCategoryResponseDto(savedEntity) >> responseDto

        when:
        def result = categoryService.create(requestDto)

        then:
        result.id == 1L
        result.name == "Nails"
    }

    def "create should throw AlreadyExistsException when name already exists"() {
        given:
        def requestDto = new CategoryRequestDto(name: "Nails")
        categoryRepository.existsByNameIgnoreCase("Nails") >> true

        when:
        categoryService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * categoryRepository.save(_)
    }

    // updateById

    def "updateById should update and return category"() {
        given:
        def requestDto = new CategoryRequestDto(name: "New Hair", description: "Updated desc")
        def existingEntity = new CategoryEntity(id: 1L, name: "Old Hair", description: "Old desc")
        def responseDto = new CategoryResponseDto(id: 1L, name: "New Hair")

        categoryRepository.findById(1L) >> Optional.of(existingEntity)
        categoryRepository.existsByNameIgnoreCase("New Hair") >> false
        categoryRepository.save(existingEntity) >> existingEntity
        categoryMapper.toCategoryResponseDto(existingEntity) >> responseDto

        when:
        def result = categoryService.updateById(1L, requestDto)

        then:
        result.name == "New Hair"
        existingEntity.name == "New Hair"
        existingEntity.description == "Updated desc"
    }

    def "updateById should throw ResourceNotFoundException when category not found"() {
        given:
        def requestDto = new CategoryRequestDto(name: "New Hair")
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        categoryService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "updateById should throw AlreadyExistsException when new name is taken"() {
        given:
        def requestDto = new CategoryRequestDto(name: "Taken Name")
        def existingEntity = new CategoryEntity(id: 1L, name: "Old Name")

        categoryRepository.findById(1L) >> Optional.of(existingEntity)
        categoryRepository.existsByNameIgnoreCase("Taken Name") >> true

        when:
        categoryService.updateById(1L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * categoryRepository.save(_)
    }

    // deleteById

    def "deleteById should delete category when it has no services or masters"() {
        given:
        def entity = new CategoryEntity(id: 1L, beautyServiceEntities: [], masters: [])
        categoryRepository.findById(1L) >> Optional.of(entity)

        when:
        categoryService.deleteById(1L)

        then:
        1 * categoryRepository.deleteById(1L)
    }

    def "deleteById should throw ResourceNotFoundException when category not found"() {
        given:
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        categoryService.deleteById(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * categoryRepository.deleteById(_)
    }

    def "deleteById should throw BadRequestException when category has services"() {
        given:
        def entity = new CategoryEntity(id: 1L, beautyServiceEntities: [Mock(BeautyServiceEntity)], masters: [])
        categoryRepository.findById(1L) >> Optional.of(entity)

        when:
        categoryService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * categoryRepository.deleteById(_)
    }

    def "deleteById should throw BadRequestException when category has masters"() {
        given:
        def entity = new CategoryEntity(id: 1L, beautyServiceEntities: [], masters: [Mock(MasterEntity)])
        categoryRepository.findById(1L) >> Optional.of(entity)

        when:
        categoryService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * categoryRepository.deleteById(_)
    }

    // searchByName

    def "searchByName should trim input and return matching categories"() {
        given:
        def entity = new CategoryEntity(id: 1L, name: "Hair")
        def responseDto = new CategoryResponseDto(id: 1L, name: "Hair")

        categoryRepository.findByNameContainingIgnoreCase("Hair") >> [entity]
        categoryMapper.toCategoryResponseDto(entity) >> responseDto

        when:
        def result = categoryService.searchByName("  Hair  ")

        then:
        result.size() == 1
        result[0].name == "Hair"
    }

    def "searchByName should throw BadRequestException when name is null or blank"() {
        when:
        categoryService.searchByName(invalidName)

        then:
        thrown(BadRequestException)
        0 * categoryRepository.findByNameContainingIgnoreCase(_)

        where:
        invalidName << [null, "", "   "]
    }
}