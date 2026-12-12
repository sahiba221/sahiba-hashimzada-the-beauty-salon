package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.UserRequestDto
import com.example.thebeautysalon.dto.response.UserResponseDto
import com.example.thebeautysalon.entity.UserEntity
import com.example.thebeautysalon.enums.EnumRole
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.UserMapper
import com.example.thebeautysalon.repository.UserRepository
import spock.lang.Specification

class UserServiceSpec extends Specification {

    UserRepository userRepository = Mock()
    UserMapper userMapper = Mock()

    UserService userService = new UserService(
            userRepository,
            userMapper
    )

    // findAllUsers

    def "findAllUsers should return all users"() {
        given:
        def user = new UserEntity(id: 1L, email: "test@mail.com")
        def responseDto = new UserResponseDto(id: 1L, email: "test@mail.com")

        userRepository.findAll() >> [user]
        userMapper.toUserResponseDto(user) >> responseDto

        when:
        def result = userService.findAllUsers()

        then:
        result.size() == 1
        result[0].email == "test@mail.com"
    }

    // findById

    def "findById should return user when found"() {
        given:
        def user = new UserEntity(id: 1L, email: "test@mail.com")
        def responseDto = new UserResponseDto(id: 1L, email: "test@mail.com")

        userRepository.findById(1L) >> Optional.of(user)
        userMapper.toUserResponseDto(user) >> responseDto

        when:
        def result = userService.findById(1L)

        then:
        result.id == 1L
        result.email == "test@mail.com"
    }

    def "findById should throw ResourceNotFoundException when not found"() {
        given:
        userRepository.findById(1L) >> Optional.empty()

        when:
        userService.findById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save and return user with default values"() {
        given:
        def requestDto = new UserRequestDto(
                fullName: "Aysel Aliyeva",
                email: "aysel@mail.com",
                phoneNumber: "+994501234567"
        )
        def newUser = new UserEntity(email: "aysel@mail.com")
        def savedUser = new UserEntity(id: 1L, email: "aysel@mail.com")
        def responseDto = new UserResponseDto(id: 1L, email: "aysel@mail.com")

        userRepository.existsByEmail("aysel@mail.com") >> false
        userRepository.existsByPhoneNumber("+994501234567") >> false
        userMapper.toUserEntity(requestDto) >> newUser
        userRepository.save(newUser) >> savedUser
        userMapper.toUserResponseDto(savedUser) >> responseDto

        when:
        def result = userService.create(requestDto)

        then:
        result.id == 1L
        newUser.enumRole == EnumRole.ROLE_CLIENT
        newUser.bonusBalance == BigDecimal.ZERO
        newUser.isActive == true
    }

    def "create should throw AlreadyExistsException when email already exists"() {
        given:
        def requestDto = new UserRequestDto(email: "aysel@mail.com", phoneNumber: "+994501234567")
        userRepository.existsByEmail("aysel@mail.com") >> true

        when:
        userService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * userRepository.save(_)
    }

    def "create should throw AlreadyExistsException when phone number already exists"() {
        given:
        def requestDto = new UserRequestDto(email: "aysel@mail.com", phoneNumber: "+994501234567")
        userRepository.existsByEmail("aysel@mail.com") >> false
        userRepository.existsByPhoneNumber("+994501234567") >> true

        when:
        userService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * userRepository.save(_)
    }

    // updateById

    def "updateById should update and return user"() {
        given:
        def requestDto = new UserRequestDto(
                fullName: "New Name",
                email: "new@mail.com",
                phoneNumber: "+994551112233"
        )
        def existingUser = new UserEntity(
                id: 1L,
                fullName: "Old Name",
                email: "old@mail.com",
                phoneNumber: "+994501234567"
        )
        def responseDto = new UserResponseDto(id: 1L, email: "new@mail.com")

        userRepository.findById(1L) >> Optional.of(existingUser)
        userRepository.existsByEmail("new@mail.com") >> false
        userRepository.existsByPhoneNumber("+994551112233") >> false
        userRepository.save(existingUser) >> existingUser
        userMapper.toUserResponseDto(existingUser) >> responseDto

        when:
        def result = userService.updateById(1L, requestDto)

        then:
        result.email == "new@mail.com"
        existingUser.fullName == "New Name"
        existingUser.email == "new@mail.com"
        existingUser.phoneNumber == "+994551112233"
    }

    def "updateById should throw ResourceNotFoundException when user not found"() {
        given:
        def requestDto = new UserRequestDto(email: "new@mail.com")
        userRepository.findById(1L) >> Optional.empty()

        when:
        userService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "updateById should throw AlreadyExistsException when new email is taken"() {
        given:
        def requestDto = new UserRequestDto(email: "taken@mail.com", phoneNumber: "+994501234567")
        def existingUser = new UserEntity(id: 1L, email: "old@mail.com", phoneNumber: "+994501234567")

        userRepository.findById(1L) >> Optional.of(existingUser)
        userRepository.existsByEmail("taken@mail.com") >> true

        when:
        userService.updateById(1L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * userRepository.save(_)
    }

    def "updateById should throw AlreadyExistsException when new phone number is taken"() {
        given:
        def requestDto = new UserRequestDto(email: "old@mail.com", phoneNumber: "+994559998877")
        def existingUser = new UserEntity(id: 1L, email: "old@mail.com", phoneNumber: "+994501234567")

        userRepository.findById(1L) >> Optional.of(existingUser)
        userRepository.existsByPhoneNumber("+994559998877") >> true

        when:
        userService.updateById(1L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * userRepository.save(_)
    }

    // deactivateUser

    def "deactivateUser should set isActive to false"() {
        given:
        def user = new UserEntity(id: 1L, isActive: true)
        userRepository.findById(1L) >> Optional.of(user)

        when:
        userService.deactivateUser(1L)

        then:
        user.isActive == false
        1 * userRepository.save(user)
    }

    def "deactivateUser should throw ResourceNotFoundException when user not found"() {
        given:
        userRepository.findById(1L) >> Optional.empty()

        when:
        userService.deactivateUser(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * userRepository.save(_)
    }

    def "deactivateUser should throw BadRequestException when user is already inactive"() {
        given:
        def user = new UserEntity(id: 1L, isActive: false)
        userRepository.findById(1L) >> Optional.of(user)

        when:
        userService.deactivateUser(1L)

        then:
        thrown(BadRequestException)
        0 * userRepository.save(_)
    }
}