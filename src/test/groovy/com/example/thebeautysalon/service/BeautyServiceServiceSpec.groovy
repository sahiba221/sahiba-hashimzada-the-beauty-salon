package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.BeautyServiceRequestDto
import com.example.thebeautysalon.dto.response.BeautyServiceResponseDto
import com.example.thebeautysalon.dto.response.CategoryResponseDto
import com.example.thebeautysalon.entity.BeautyServiceEntity
import com.example.thebeautysalon.entity.BookingEntity
import com.example.thebeautysalon.entity.CategoryEntity
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.BeautyServiceMapper
import com.example.thebeautysalon.mapper.CategoryMapper
import com.example.thebeautysalon.repository.BeautyServiceRepository
import com.example.thebeautysalon.repository.CategoryRepository
import spock.lang.Specification

class BeautyServiceServiceSpec extends Specification {

    BeautyServiceRepository beautyServiceRepository = Mock()
    CategoryRepository categoryRepository = Mock()
    CategoryMapper categoryMapper = Mock()
    BeautyServiceMapper beautyServiceMapper = Mock()

    BeautyServiceService beautyServiceService = new BeautyServiceService(
            beautyServiceRepository,
            categoryRepository,
            categoryMapper,
            beautyServiceMapper
    )

    // getAllServices

    def "getAllServices should return all services"() {
        given:
        def entity = new BeautyServiceEntity(id: 1L, name: "Haircut")
        def responseDto = new BeautyServiceResponseDto(id: 1L, name: "Haircut")

        beautyServiceRepository.findAll() >> [entity]
        beautyServiceMapper.toBeautyServiceResponseDto(entity) >> responseDto

        when:
        def result = beautyServiceService.getAllServices()

        then:
        result.size() == 1
        result[0].name == "Haircut"
    }

    // getAllByCategoryId

    def "getAllByCategoryId should return services when category exists"() {
        given:
        def category = new CategoryEntity(id: 1L)
        def entity = new BeautyServiceEntity(id: 10L, name: "Manicure")
        def responseDto = new BeautyServiceResponseDto(id: 10L, name: "Manicure")

        categoryRepository.findById(1L) >> Optional.of(category)
        beautyServiceRepository.findAllByCategoryId(1L) >> [entity]
        beautyServiceMapper.toBeautyServiceResponseDto(entity) >> responseDto

        when:
        def result = beautyServiceService.getAllByCategoryId(1L)

        then:
        result.size() == 1
        result[0].name == "Manicure"
    }

    def "getAllByCategoryId should throw ResourceNotFoundException when category not found"() {
        given:
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        beautyServiceService.getAllByCategoryId(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // findByIdCategory

    def "findByIdCategory should return category when found"() {
        given:
        def category = new CategoryEntity(id: 1L)
        def responseDto = new CategoryResponseDto(id: 1L)

        categoryRepository.findById(1L) >> Optional.of(category)
        categoryMapper.toCategoryResponseDto(category) >> responseDto

        when:
        def result = beautyServiceService.findByIdCategory(1L)

        then:
        result != null
        result.id == 1L
    }

    def "findByIdCategory should throw ResourceNotFoundException when not found"() {
        given:
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        beautyServiceService.findByIdCategory(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // findByIdBeautyService

    def "findByIdBeautyService should return service when found"() {
        given:
        def entity = new BeautyServiceEntity(id: 1L, name: "Haircut")
        def responseDto = new BeautyServiceResponseDto(id: 1L, name: "Haircut")

        beautyServiceRepository.findById(1L) >> Optional.of(entity)
        beautyServiceMapper.toBeautyServiceResponseDto(entity) >> responseDto

        when:
        def result = beautyServiceService.findByIdBeautyService(1L)

        then:
        result.id == 1L
        result.name == "Haircut"
    }

    def "findByIdBeautyService should throw ResourceNotFoundException when not found"() {
        given:
        beautyServiceRepository.findById(1L) >> Optional.empty()

        when:
        beautyServiceService.findByIdBeautyService(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save and return beauty service"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "Haircut", categoryId: 1L)
        def entity = new BeautyServiceEntity(name: "Haircut")
        def savedEntity = new BeautyServiceEntity(id: 1L, name: "Haircut")
        def category = new CategoryEntity(id: 1L)
        def responseDto = new BeautyServiceResponseDto(id: 1L, name: "Haircut")

        beautyServiceRepository.existsByNameIgnoreCase("Haircut") >> false
        beautyServiceMapper.toBeautyServiceEntity(requestDto) >> entity
        categoryRepository.findById(1L) >> Optional.of(category)
        beautyServiceRepository.save(entity) >> savedEntity
        beautyServiceMapper.toBeautyServiceResponseDto(savedEntity) >> responseDto

        when:
        def result = beautyServiceService.create(requestDto)

        then:
        result.id == 1L
        result.name == "Haircut"
        entity.category == category
    }

    def "create should throw AlreadyExistsException when name already exists"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "Haircut", categoryId: 1L)
        beautyServiceRepository.existsByNameIgnoreCase("Haircut") >> true

        when:
        beautyServiceService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * beautyServiceRepository.save(_)
    }

    def "create should throw ResourceNotFoundException when category not found"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "Haircut", categoryId: 99L)
        def entity = new BeautyServiceEntity(name: "Haircut")

        beautyServiceRepository.existsByNameIgnoreCase("Haircut") >> false
        beautyServiceMapper.toBeautyServiceEntity(requestDto) >> entity
        categoryRepository.findById(99L) >> Optional.empty()

        when:
        beautyServiceService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
        0 * beautyServiceRepository.save(_)
    }

    // updateById

    def "updateById should update and return beauty service"() {
        given:
        def requestDto = new BeautyServiceRequestDto(
                name: "New Haircut",
                description: "Updated desc",
                price: BigDecimal.valueOf(40),
                durationMinutes: 45,
                categoryId: 2L
        )
        def existingEntity = new BeautyServiceEntity(id: 1L, name: "Old Haircut")
        def newCategory = new CategoryEntity(id: 2L)
        def responseDto = new BeautyServiceResponseDto(id: 1L, name: "New Haircut")

        beautyServiceRepository.findById(1L) >> Optional.of(existingEntity)
        beautyServiceRepository.existsByNameIgnoreCase("New Haircut") >> false
        categoryRepository.findById(2L) >> Optional.of(newCategory)
        beautyServiceRepository.save(existingEntity) >> existingEntity
        beautyServiceMapper.toBeautyServiceResponseDto(existingEntity) >> responseDto

        when:
        def result = beautyServiceService.updateById(1L, requestDto)

        then:
        result.name == "New Haircut"
        existingEntity.name == "New Haircut"
        existingEntity.description == "Updated desc"
        existingEntity.price == BigDecimal.valueOf(40)
        existingEntity.durationMinutes == 45
        existingEntity.category == newCategory
    }

    def "updateById should throw ResourceNotFoundException when service not found"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "New Haircut", categoryId: 1L)
        beautyServiceRepository.findById(1L) >> Optional.empty()

        when:
        beautyServiceService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "updateById should throw AlreadyExistsException when new name is taken"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "Taken Name", categoryId: 1L)
        def existingEntity = new BeautyServiceEntity(id: 1L, name: "Old Name")

        beautyServiceRepository.findById(1L) >> Optional.of(existingEntity)
        beautyServiceRepository.existsByNameIgnoreCase("Taken Name") >> true

        when:
        beautyServiceService.updateById(1L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * beautyServiceRepository.save(_)
    }

    def "updateById should throw ResourceNotFoundException when category not found"() {
        given:
        def requestDto = new BeautyServiceRequestDto(name: "New Haircut", categoryId: 99L)
        def existingEntity = new BeautyServiceEntity(id: 1L, name: "Old Haircut")

        beautyServiceRepository.findById(1L) >> Optional.of(existingEntity)
        beautyServiceRepository.existsByNameIgnoreCase("New Haircut") >> false
        categoryRepository.findById(99L) >> Optional.empty()

        when:
        beautyServiceService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
        0 * beautyServiceRepository.save(_)
    }

    // deleteById

    def "deleteById should delete service when it has no bookings"() {
        given:
        def entity = new BeautyServiceEntity(id: 1L, bookings: [])
        beautyServiceRepository.findById(1L) >> Optional.of(entity)

        when:
        beautyServiceService.deleteById(1L)

        then:
        1 * beautyServiceRepository.deleteById(1L)
    }

    def "deleteById should throw ResourceNotFoundException when service not found"() {
        given:
        beautyServiceRepository.findById(1L) >> Optional.empty()

        when:
        beautyServiceService.deleteById(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * beautyServiceRepository.deleteById(_)
    }

    def "deleteById should throw BadRequestException when service has bookings"() {
        given:
        def entity = new BeautyServiceEntity(id: 1L, bookings: [Mock(BookingEntity)])
        beautyServiceRepository.findById(1L) >> Optional.of(entity)

        when:
        beautyServiceService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * beautyServiceRepository.deleteById(_)
    }
}