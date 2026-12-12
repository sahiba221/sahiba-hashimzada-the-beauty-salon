package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.WorkScheduleRequestDto
import com.example.thebeautysalon.dto.response.WorkScheduleResponseDto
import com.example.thebeautysalon.entity.MasterEntity
import com.example.thebeautysalon.entity.WorkScheduleEntity
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.WorkScheduleMapper
import com.example.thebeautysalon.repository.MasterRepository
import com.example.thebeautysalon.repository.WorkScheduleRepository
import spock.lang.Specification

import java.time.DayOfWeek
import java.time.LocalTime

class WorkScheduleServiceSpec extends Specification {

    WorkScheduleRepository workScheduleRepository = Mock()
    WorkScheduleMapper workScheduleMapper = Mock()
    MasterRepository masterRepository = Mock()

    WorkScheduleService workScheduleService = new WorkScheduleService(
            workScheduleRepository,
            workScheduleMapper,
            masterRepository
    )

    // findAllSchedules

    def "findAllSchedules should return all schedules"() {
        given:
        def schedule = new WorkScheduleEntity(id: 1L, dayOfWeek: DayOfWeek.MONDAY)
        def responseDto = new WorkScheduleResponseDto(id: 1L, dayOfWeek: DayOfWeek.MONDAY)

        workScheduleRepository.findAll() >> [schedule]
        workScheduleMapper.toWorkScheduleResponseDto(schedule) >> responseDto

        when:
        def result = workScheduleService.findAllSchedules()

        then:
        result.size() == 1
        result[0].dayOfWeek == DayOfWeek.MONDAY
    }

    // findById

    def "findById should return schedule when found"() {
        given:
        def schedule = new WorkScheduleEntity(id: 1L, dayOfWeek: DayOfWeek.TUESDAY)
        def responseDto = new WorkScheduleResponseDto(id: 1L, dayOfWeek: DayOfWeek.TUESDAY)

        workScheduleRepository.findById(1L) >> Optional.of(schedule)
        workScheduleMapper.toWorkScheduleResponseDto(schedule) >> responseDto

        when:
        def result = workScheduleService.findById(1L)

        then:
        result.id == 1L
        result.dayOfWeek == DayOfWeek.TUESDAY
    }

    def "findById should throw ResourceNotFoundException when not found"() {
        given:
        workScheduleRepository.findById(1L) >> Optional.empty()

        when:
        workScheduleService.findById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save and return working day schedule"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def master = new MasterEntity(id: 1L)
        def newSchedule = new WorkScheduleEntity(dayOfWeek: DayOfWeek.MONDAY, isWorking: true)
        def savedSchedule = new WorkScheduleEntity(id: 10L, dayOfWeek: DayOfWeek.MONDAY, isWorking: true)
        def responseDto = new WorkScheduleResponseDto(id: 10L, dayOfWeek: DayOfWeek.MONDAY)

        masterRepository.findById(1L) >> Optional.of(master)
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.MONDAY) >> false
        workScheduleMapper.toWorkScheduleEntity(requestDto) >> newSchedule
        workScheduleRepository.save(newSchedule) >> savedSchedule
        workScheduleMapper.toWorkScheduleResponseDto(savedSchedule) >> responseDto

        when:
        def result = workScheduleService.create(requestDto)

        then:
        result.id == 10L
        newSchedule.master == master
    }

    def "create should clear start and end time when isWorking is false"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.SUNDAY,
                isWorking: false,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def master = new MasterEntity(id: 1L)
        def newSchedule = new WorkScheduleEntity(
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def savedSchedule = new WorkScheduleEntity(id: 11L)
        def responseDto = new WorkScheduleResponseDto(id: 11L)

        masterRepository.findById(1L) >> Optional.of(master)
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.SUNDAY) >> false
        workScheduleMapper.toWorkScheduleEntity(requestDto) >> newSchedule
        workScheduleRepository.save(newSchedule) >> savedSchedule
        workScheduleMapper.toWorkScheduleResponseDto(savedSchedule) >> responseDto

        when:
        def result = workScheduleService.create(requestDto)

        then:
        result.id == 11L
        newSchedule.startTime == null
        newSchedule.endTime == null
    }

    def "create should throw ResourceNotFoundException when master not found"() {
        given:
        def requestDto = new WorkScheduleRequestDto(masterId: 1L, dayOfWeek: DayOfWeek.MONDAY)
        masterRepository.findById(1L) >> Optional.empty()

        when:
        workScheduleService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
        0 * workScheduleRepository.save(_)
    }

    def "create should throw AlreadyExistsException when schedule already exists for that day"() {
        given:
        def requestDto = new WorkScheduleRequestDto(masterId: 1L, dayOfWeek: DayOfWeek.MONDAY)
        masterRepository.findById(1L) >> Optional.of(new MasterEntity(id: 1L))
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.MONDAY) >> true

        when:
        workScheduleService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * workScheduleRepository.save(_)
    }

    def "create should throw BadRequestException when working day times are missing"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true,
                startTime: start,
                endTime: end
        )
        masterRepository.findById(1L) >> Optional.of(new MasterEntity(id: 1L))
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.MONDAY) >> false
        workScheduleMapper.toWorkScheduleEntity(requestDto) >> new WorkScheduleEntity()

        when:
        workScheduleService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * workScheduleRepository.save(_)

        where:
        start               | end
        null                | LocalTime.of(18, 0)
        LocalTime.of(9, 0)  | null
    }

    def "create should throw BadRequestException when startTime is not before endTime"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true,
                startTime: LocalTime.of(18, 0),
                endTime: LocalTime.of(9, 0)
        )
        masterRepository.findById(1L) >> Optional.of(new MasterEntity(id: 1L))
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.MONDAY) >> false
        workScheduleMapper.toWorkScheduleEntity(requestDto) >> new WorkScheduleEntity()

        when:
        workScheduleService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * workScheduleRepository.save(_)
    }

    // updateById

    def "updateById should update and return working day schedule"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.WEDNESDAY,
                isWorking: true,
                startTime: LocalTime.of(10, 0),
                endTime: LocalTime.of(19, 0)
        )
        def master = new MasterEntity(id: 1L)
        def existingSchedule = new WorkScheduleEntity(
                id: 5L,
                master: master,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true
        )
        def responseDto = new WorkScheduleResponseDto(id: 5L, dayOfWeek: DayOfWeek.WEDNESDAY)

        workScheduleRepository.findById(5L) >> Optional.of(existingSchedule)
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.WEDNESDAY) >> false
        masterRepository.findById(1L) >> Optional.of(master)
        workScheduleRepository.save(existingSchedule) >> existingSchedule
        workScheduleMapper.toWorkScheduleResponseDto(existingSchedule) >> responseDto

        when:
        def result = workScheduleService.updateById(5L, requestDto)

        then:
        result.dayOfWeek == DayOfWeek.WEDNESDAY
        existingSchedule.startTime == LocalTime.of(10, 0)
        existingSchedule.endTime == LocalTime.of(19, 0)
    }

    def "updateById should clear times when updated to non-working day"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: false
        )
        def master = new MasterEntity(id: 1L)
        def existingSchedule = new WorkScheduleEntity(
                id: 5L,
                master: master,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true,
                startTime: LocalTime.of(9, 0),
                endTime: LocalTime.of(18, 0)
        )
        def responseDto = new WorkScheduleResponseDto(id: 5L)

        workScheduleRepository.findById(5L) >> Optional.of(existingSchedule)
        masterRepository.findById(1L) >> Optional.of(master)
        workScheduleRepository.save(existingSchedule) >> existingSchedule
        workScheduleMapper.toWorkScheduleResponseDto(existingSchedule) >> responseDto

        when:
        workScheduleService.updateById(5L, requestDto)

        then:
        existingSchedule.isWorking == false
        existingSchedule.startTime == null
        existingSchedule.endTime == null
    }

    def "updateById should throw ResourceNotFoundException when schedule not found"() {
        given:
        def requestDto = new WorkScheduleRequestDto(masterId: 1L, dayOfWeek: DayOfWeek.MONDAY)
        workScheduleRepository.findById(5L) >> Optional.empty()

        when:
        workScheduleService.updateById(5L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "updateById should throw AlreadyExistsException when master or day changed to existing schedule"() {
        given:
        def requestDto = new WorkScheduleRequestDto(masterId: 1L, dayOfWeek: DayOfWeek.FRIDAY)
        def existingSchedule = new WorkScheduleEntity(
                id: 5L,
                master: new MasterEntity(id: 1L),
                dayOfWeek: DayOfWeek.MONDAY
        )

        workScheduleRepository.findById(5L) >> Optional.of(existingSchedule)
        workScheduleRepository.existsByMasterIdAndDayOfWeek(1L, DayOfWeek.FRIDAY) >> true

        when:
        workScheduleService.updateById(5L, requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * workScheduleRepository.save(_)
    }

    def "updateById should throw BadRequestException when startTime is not before endTime"() {
        given:
        def requestDto = new WorkScheduleRequestDto(
                masterId: 1L,
                dayOfWeek: DayOfWeek.MONDAY,
                isWorking: true,
                startTime: LocalTime.of(17, 0),
                endTime: LocalTime.of(17, 0)
        )
        def master = new MasterEntity(id: 1L)
        def existingSchedule = new WorkScheduleEntity(
                id: 5L,
                master: master,
                dayOfWeek: DayOfWeek.MONDAY
        )

        workScheduleRepository.findById(5L) >> Optional.of(existingSchedule)
        masterRepository.findById(1L) >> Optional.of(master)

        when:
        workScheduleService.updateById(5L, requestDto)

        then:
        thrown(BadRequestException)
        0 * workScheduleRepository.save(_)
    }

    // deleteById

    def "deleteById should delete schedule when found"() {
        given:
        def schedule = new WorkScheduleEntity(id: 1L)
        workScheduleRepository.findById(1L) >> Optional.of(schedule)

        when:
        workScheduleService.deleteById(1L)

        then:
        1 * workScheduleRepository.delete(schedule)
    }

    def "deleteById should throw ResourceNotFoundException when schedule not found"() {
        given:
        workScheduleRepository.findById(1L) >> Optional.empty()

        when:
        workScheduleService.deleteById(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * workScheduleRepository.delete(_)
    }
}