package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.MasterRequestDto
import com.example.thebeautysalon.dto.response.MasterResponseDto
import com.example.thebeautysalon.entity.BookingEntity
import com.example.thebeautysalon.entity.CategoryEntity
import com.example.thebeautysalon.entity.MasterEntity
import com.example.thebeautysalon.entity.UserEntity
import com.example.thebeautysalon.entity.WorkScheduleEntity
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.MasterMapper
import com.example.thebeautysalon.repository.CategoryRepository
import com.example.thebeautysalon.repository.MasterRepository
import com.example.thebeautysalon.repository.UserRepository
import spock.lang.Specification

class MasterServiceSpec extends Specification {

    MasterRepository masterRepository = Mock()
    MasterMapper masterMapper = Mock()
    CategoryRepository categoryRepository = Mock()
    UserRepository userRepository = Mock()

    MasterService masterService = new MasterService(
            masterRepository,
            masterMapper,
            categoryRepository,
            userRepository
    )

    // findAll

    def "findAll should return all masters"() {
        given:
        def entity = new MasterEntity(id: 1L, specialization: "Hair Stylist")
        def responseDto = new MasterResponseDto(id: 1L, specialization: "Hair Stylist")

        masterRepository.findAll() >> [entity]
        masterMapper.toMasterResponseDto(entity) >> responseDto

        when:
        def result = masterService.findAll()

        then:
        result.size() == 1
        result[0].specialization == "Hair Stylist"
    }

    // findById

    def "findById should return master when found"() {
        given:
        def entity = new MasterEntity(id: 1L)
        def responseDto = new MasterResponseDto(id: 1L)

        masterRepository.findById(1L) >> Optional.of(entity)
        masterMapper.toMasterResponseDto(entity) >> responseDto

        when:
        def result = masterService.findById(1L)

        then:
        result.id == 1L
    }

    def "findById should throw ResourceNotFoundException when not found"() {
        given:
        masterRepository.findById(1L) >> Optional.empty()

        when:
        masterService.findById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save and return master"() {
        given:
        def requestDto = new MasterRequestDto(
                categoryId: 1L,
                userId: 2L,
                experienceYears: 5,
                specialization: "Colorist"
        )
        def newMaster = new MasterEntity()
        def savedMaster = new MasterEntity(id: 10L)
        def category = new CategoryEntity(id: 1L)
        def user = new UserEntity(id: 2L)
        def responseDto = new MasterResponseDto(id: 10L)

        masterMapper.toMasterEntity(requestDto) >> newMaster
        categoryRepository.findById(1L) >> Optional.of(category)
        userRepository.findById(2L) >> Optional.of(user)
        masterRepository.existsByUserId(2L) >> false
        masterRepository.save(newMaster) >> savedMaster
        masterMapper.toMasterResponseDto(savedMaster) >> responseDto

        when:
        def result = masterService.create(requestDto)

        then:
        result.id == 10L
        newMaster.category == category
        newMaster.user == user
        newMaster.rating == BigDecimal.valueOf(0)
        newMaster.experienceYears == 5
        newMaster.specialization == "Colorist"
    }

    def "create should throw ResourceNotFoundException when category not found"() {
        given:
        def requestDto = new MasterRequestDto(categoryId: 1L, userId: 2L)
        masterMapper.toMasterEntity(requestDto) >> new MasterEntity()
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        masterService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
        0 * masterRepository.save(_)
    }

    def "create should throw ResourceNotFoundException when user not found"() {
        given:
        def requestDto = new MasterRequestDto(categoryId: 1L, userId: 2L)
        masterMapper.toMasterEntity(requestDto) >> new MasterEntity()
        categoryRepository.findById(1L) >> Optional.of(new CategoryEntity(id: 1L))
        userRepository.findById(2L) >> Optional.empty()

        when:
        masterService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
        0 * masterRepository.save(_)
    }

    def "create should throw AlreadyExistsException when user is already a master"() {
        given:
        def requestDto = new MasterRequestDto(categoryId: 1L, userId: 2L)
        masterMapper.toMasterEntity(requestDto) >> new MasterEntity()
        categoryRepository.findById(1L) >> Optional.of(new CategoryEntity(id: 1L))
        userRepository.findById(2L) >> Optional.of(new UserEntity(id: 2L))
        masterRepository.existsByUserId(2L) >> true

        when:
        masterService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * masterRepository.save(_)
    }

    // updateById

    def "updateById should update and return master"() {
        given:
        def requestDto = new MasterRequestDto(
                categoryId: 2L,
                userId: 3L,
                experienceYears: 7,
                specialization: "Senior Stylist"
        )
        def existingMaster = new MasterEntity(id: 1L, user: new UserEntity(id: 2L))
        def newCategory = new CategoryEntity(id: 2L)
        def newUser = new UserEntity(id: 3L)
        def responseDto = new MasterResponseDto(id: 1L, specialization: "Senior Stylist")

        masterRepository.findById(1L) >> Optional.of(existingMaster)
        categoryRepository.findById(2L) >> Optional.of(newCategory)
        userRepository.findById(3L) >> Optional.of(newUser)
        masterRepository.existsByUserId(3L) >> false
        masterRepository.save(existingMaster) >> existingMaster
        masterMapper.toMasterResponseDto(existingMaster) >> responseDto

        when:
        def result = masterService.updateById(1L, requestDto)

        then:
        result.specialization == "Senior Stylist"
        existingMaster.category == newCategory
        existingMaster.user == newUser
        existingMaster.experienceYears == 7
    }

    def "updateById should throw ResourceNotFoundException when master not found"() {
        given:
        def requestDto = new MasterRequestDto(categoryId: 1L, userId: 2L)
        masterRepository.findById(1L) >> Optional.empty()

        when:
        masterService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "updateById should throw AlreadyExistsException when new user is already a master"() {
        given:
        def requestDto = new MasterRequestDto(categoryId: 1L, userId: 3L)
        def existingMaster = new MasterEntity(id: 1L, user: new UserEntity(id: 2L))

        masterRepository.findById(1L) >> Optional.of(existingMaster)
        categoryRepository.findById(1L) >> Optional.of(new CategoryEntity(id: 1L))
        userRepository.findById(3L) >> Optional.of(new UserEntity(id: 3L))
        masterRepository.existsByUserId(3L) >> true

        when:
        masterService.updateById(1L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * masterRepository.save(_)
    }

    // deleteById

    def "deleteById should delete master when no bookings or work schedules exist"() {
        given:
        def master = new MasterEntity(id: 1L, bookings: [], workScheduleEntities: [])
        masterRepository.findById(1L) >> Optional.of(master)

        when:
        masterService.deleteById(1L)

        then:
        1 * masterRepository.deleteById(1L)
    }

    def "deleteById should throw ResourceNotFoundException when master not found"() {
        given:
        masterRepository.findById(1L) >> Optional.empty()

        when:
        masterService.deleteById(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * masterRepository.deleteById(_)
    }

    def "deleteById should throw BadRequestException when master has bookings"() {
        given:
        def master = new MasterEntity(id: 1L, bookings: [Mock(BookingEntity)], workScheduleEntities: [])
        masterRepository.findById(1L) >> Optional.of(master)

        when:
        masterService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * masterRepository.deleteById(_)
    }

    def "deleteById should throw BadRequestException when master has work schedules"() {
        given:
        def master = new MasterEntity(id: 1L, bookings: [], workScheduleEntities: [Mock(WorkScheduleEntity)])
        masterRepository.findById(1L) >> Optional.of(master)

        when:
        masterService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * masterRepository.deleteById(_)
    }

    // getAllByCategoryId

    def "getAllByCategoryId should return masters when category exists"() {
        given:
        def category = new CategoryEntity(id: 1L)
        def entity = new MasterEntity(id: 5L)
        def responseDto = new MasterResponseDto(id: 5L)

        categoryRepository.findById(1L) >> Optional.of(category)
        masterRepository.findAllByCategoryId(1L) >> [entity]
        masterMapper.toMasterResponseDto(entity) >> responseDto

        when:
        def result = masterService.getAllByCategoryId(1L)

        then:
        result.size() == 1
        result[0].id == 5L
    }

    def "getAllByCategoryId should throw ResourceNotFoundException when category not found"() {
        given:
        categoryRepository.findById(1L) >> Optional.empty()

        when:
        masterService.getAllByCategoryId(1L)

        then:
        thrown(ResourceNotFoundException)
    }
}