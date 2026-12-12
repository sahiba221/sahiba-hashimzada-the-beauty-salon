package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.BookingRequestDto
import com.example.thebeautysalon.dto.response.BookingResponseDto
import com.example.thebeautysalon.entity.*
import com.example.thebeautysalon.enums.EnumStatus
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.BookingMapper
import com.example.thebeautysalon.repository.*
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

class BookingServiceSpec extends Specification {

    BookingRepository bookingRepository = Mock()
    BookingMapper bookingMapper = Mock()
    MasterRepository masterRepository = Mock()
    UserRepository userRepository = Mock()
    BeautyServiceRepository beautyServiceRepository = Mock()
    WorkScheduleRepository workScheduleRepository = Mock()

    BookingService bookingService = new BookingService(
            bookingRepository,
            bookingMapper,
            masterRepository,
            userRepository,
            beautyServiceRepository,
            workScheduleRepository
    )

    // getAllBookings

    def "getAllBookings should return all bookings"() {
        given:
        def booking = new BookingEntity(id: 1L)
        def responseDto = new BookingResponseDto(id: 1L)

        bookingRepository.findAll() >> [booking]
        bookingMapper.toBookingResponseDto(booking) >> responseDto

        when:
        def result = bookingService.getAllBookings()

        then:
        result.size() == 1
        result[0].id == 1L
    }

//    findById

    def "findById should return booking when found"() {
        given:
        def booking = new BookingEntity(id: 1L)
        def responseDto = new BookingResponseDto(id: 1L)

        bookingRepository.findById(1L) >> Optional.of(booking)
        bookingMapper.toBookingResponseDto(booking) >> responseDto

        when:
        def result = bookingService.findById(1L)

        then:
        result.id == 1L
    }

    def "findById should throw ResourceNotFoundException when not found"() {
        given:
        bookingRepository.findById(1L) >> Optional.empty()

        when:
        bookingService.findById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

//    create
    def "create should save and return booking when all data is valid"() {
        given:
        def tomorrow = LocalDate.now().plusDays(1)
        def requestDto = new BookingRequestDto(
                userId: 1L,
                masterId: 2L,
                beautyServiceId: 3L,
                bookingDate: tomorrow,
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(11, 0)
        )
        def newBooking = new BookingEntity()
        def savedBooking = new BookingEntity(id: 100L)
        def master = new MasterEntity(id: 2L)
        def user = new UserEntity(id: 1L)
        def service = new BeautyServiceEntity(id: 3L, price: BigDecimal.valueOf(50))
        def schedule = new WorkScheduleEntity(
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def responseDto = new BookingResponseDto(id: 100L)

        bookingMapper.toBookingEntity(requestDto) >> newBooking
        masterRepository.findById(2L) >> Optional.of(master)
        userRepository.findById(1L) >> Optional.of(user)
        beautyServiceRepository.findById(3L) >> Optional.of(service)
        workScheduleRepository.findByMasterIdAndDayOfWeek(2L, tomorrow.getDayOfWeek()) >> Optional.of(schedule)
        bookingRepository.findByMasterIdAndBookingDate(2L, tomorrow) >> []
        bookingRepository.save(newBooking) >> savedBooking
        bookingMapper.toBookingResponseDto(savedBooking) >> responseDto

        when:
        def result = bookingService.create(requestDto)

        then:
        result.id == 100L
        newBooking.enumStatus == EnumStatus.PENDING
        newBooking.price == BigDecimal.valueOf(50)
    }

    def "create should throw BadRequestException when date is in the past"() {
        given:
        def requestDto = new BookingRequestDto(
                bookingDate: LocalDate.now().minusDays(1),
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(11, 0)
        )

        when:
        bookingService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "create should throw BadRequestException when startTime is after endTime"() {
        given:
        def requestDto = new BookingRequestDto(
                bookingDate: LocalDate.now().plusDays(1),
                startTime: LocalTime.of(12, 0),
                endTime: LocalTime.of(11, 0)
        )

        when:
        bookingService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "create should throw ResourceNotFoundException when master not found"() {
        given:
        def requestDto = new BookingRequestDto(
                masterId: 2L,
                bookingDate: LocalDate.now().plusDays(1),
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(11, 0)
        )
        bookingMapper.toBookingEntity(requestDto) >> new BookingEntity()
        masterRepository.findById(2L) >> Optional.empty()

        when:
        bookingService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "create should throw BadRequestException when master is not working that day"() {
        given:
        def tomorrow = LocalDate.now().plusDays(1)
        def requestDto = new BookingRequestDto(
                userId: 1L,
                masterId: 2L,
                beautyServiceId: 3L,
                bookingDate: tomorrow,
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(11, 0)
        )
        def schedule = new WorkScheduleEntity(isWorking: false)

        bookingMapper.toBookingEntity(requestDto) >> new BookingEntity()
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(1L) >> Optional.of(new UserEntity(id: 1L))
        beautyServiceRepository.findById(3L) >> Optional.of(new BeautyServiceEntity(id: 3L))
        workScheduleRepository.findByMasterIdAndDayOfWeek(2L, tomorrow.getDayOfWeek()) >> Optional.of(schedule)

        when:
        bookingService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "create should throw BadRequestException when time is outside working hours"() {
        given:
        def tomorrow = LocalDate.now().plusDays(1)
        def requestDto = new BookingRequestDto(
                userId: 1L,
                masterId: 2L,
                beautyServiceId: 3L,
                bookingDate: tomorrow,
                startTime: LocalTime.of(19, 0),
                endTime: LocalTime.of(20, 0)
        )
        def schedule = new WorkScheduleEntity(
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )

        bookingMapper.toBookingEntity(requestDto) >> new BookingEntity()
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(1L) >> Optional.of(new UserEntity(id: 1L))
        beautyServiceRepository.findById(3L) >> Optional.of(new BeautyServiceEntity(id: 3L))
        workScheduleRepository.findByMasterIdAndDayOfWeek(2L, tomorrow.getDayOfWeek()) >> Optional.of(schedule)

        when:
        bookingService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "create should throw BadRequestException when time overlaps with another booking"() {
        given:
        def tomorrow = LocalDate.now().plusDays(1)
        def requestDto = new BookingRequestDto(
                userId: 1L,
                masterId: 2L,
                beautyServiceId: 3L,
                bookingDate: tomorrow,
                startTime: LocalTime.of(10, 30),
                endTime: LocalTime.of(11, 30)
        )
        def schedule = new WorkScheduleEntity(
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def existingBooking = new BookingEntity(
                id: 50L,
                enumStatus: EnumStatus.PENDING,
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(11, 0)
        )

        bookingMapper.toBookingEntity(requestDto) >> new BookingEntity()
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(1L) >> Optional.of(new UserEntity(id: 1L))
        beautyServiceRepository.findById(3L) >> Optional.of(new BeautyServiceEntity(id: 3L))
        workScheduleRepository.findByMasterIdAndDayOfWeek(2L, tomorrow.getDayOfWeek()) >> Optional.of(schedule)
        bookingRepository.findByMasterIdAndBookingDate(2L, tomorrow) >> [existingBooking]

        when:
        bookingService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

//    update

    def "updateById should update booking when valid"() {
        given:
        def tomorrow = LocalDate.now().plusDays(1)
        def requestDto = new BookingRequestDto(
                userId: 1L,
                masterId: 2L,
                beautyServiceId: 3L,
                bookingDate: tomorrow,
                startTime: LocalTime.of(14, 0),
                endTime: LocalTime.of(15, 0)
        )
        def existingBooking = new BookingEntity(id: 10L, enumStatus: EnumStatus.PENDING)
        def master = new MasterEntity(id: 2L)
        def user = new UserEntity(id: 1L)
        def service = new BeautyServiceEntity(id: 3L, price: BigDecimal.valueOf(70))
        def schedule = new WorkScheduleEntity(
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def responseDto = new BookingResponseDto(id: 10L)

        bookingRepository.findById(10L) >> Optional.of(existingBooking)
        masterRepository.findById(2L) >> Optional.of(master)
        userRepository.findById(1L) >> Optional.of(user)
        beautyServiceRepository.findById(3L) >> Optional.of(service)
        workScheduleRepository.findByMasterIdAndDayOfWeek(2L, tomorrow.getDayOfWeek()) >> Optional.of(schedule)
        bookingRepository.findByMasterIdAndBookingDate(2L, tomorrow) >> [existingBooking]
        bookingRepository.save(existingBooking) >> existingBooking
        bookingMapper.toBookingResponseDto(existingBooking) >> responseDto

        when:
        def result = bookingService.updateById(10L, requestDto)

        then:
        result.id == 10L
        existingBooking.price == BigDecimal.valueOf(70)
        existingBooking.startTime == LocalTime.of(14, 0)
    }

    def "updateById should throw BadRequestException when booking is already completed"() {
        given:
        def requestDto = new BookingRequestDto(
                bookingDate: LocalDate.now().plusDays(1),
                startTime: LocalTime.of(14, 0),
                endTime: LocalTime.of(15, 0)
        )
        def completedBooking = new BookingEntity(id: 10L, enumStatus: EnumStatus.COMPLETED)
        bookingRepository.findById(10L) >> Optional.of(completedBooking)

        when:
        bookingService.updateById(10L, requestDto)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

//    completeBooking

    def "completeBooking should set status to COMPLETED"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.PENDING)
        def responseDto = new BookingResponseDto(id: 1L)

        bookingRepository.findById(1L) >> Optional.of(booking)
        bookingRepository.save(booking) >> booking
        bookingMapper.toBookingResponseDto(booking) >> responseDto

        when:
        def result = bookingService.completeBooking(1L)

        then:
        result.id == 1L
        booking.enumStatus == EnumStatus.COMPLETED
    }

    def "completeBooking should throw BadRequestException when booking is cancelled"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.CANCELLED)
        bookingRepository.findById(1L) >> Optional.of(booking)

        when:
        bookingService.completeBooking(1L)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "completeBooking should throw BadRequestException when booking is already completed"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.COMPLETED)
        bookingRepository.findById(1L) >> Optional.of(booking)

        when:
        bookingService.completeBooking(1L)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

//    deleteById

    def "deleteById should set status to CANCELLED"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.PENDING)
        bookingRepository.findById(1L) >> Optional.of(booking)

        when:
        bookingService.deleteById(1L)

        then:
        booking.enumStatus == EnumStatus.CANCELLED
        1 * bookingRepository.save(booking)
    }

    def "deleteById should throw BadRequestException when booking is already completed"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.COMPLETED)
        bookingRepository.findById(1L) >> Optional.of(booking)

        when:
        bookingService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }

    def "deleteById should throw BadRequestException when booking is already cancelled"() {
        given:
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.CANCELLED)
        bookingRepository.findById(1L) >> Optional.of(booking)

        when:
        bookingService.deleteById(1L)

        then:
        thrown(BadRequestException)
        0 * bookingRepository.save(_)
    }
}