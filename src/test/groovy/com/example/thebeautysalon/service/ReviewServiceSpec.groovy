package com.example.thebeautysalon.service

import com.example.thebeautysalon.dto.request.ReviewRequestDto
import com.example.thebeautysalon.dto.response.ReviewResponseDto
import com.example.thebeautysalon.entity.BookingEntity
import com.example.thebeautysalon.entity.MasterEntity
import com.example.thebeautysalon.entity.ReviewEntity
import com.example.thebeautysalon.entity.UserEntity
import com.example.thebeautysalon.enums.EnumStatus
import com.example.thebeautysalon.exception.AlreadyExistsException
import com.example.thebeautysalon.exception.BadRequestException
import com.example.thebeautysalon.exception.ResourceNotFoundException
import com.example.thebeautysalon.mapper.ReviewMapper
import com.example.thebeautysalon.repository.BookingRepository
import com.example.thebeautysalon.repository.MasterRepository
import com.example.thebeautysalon.repository.ReviewRepository
import com.example.thebeautysalon.repository.UserRepository
import spock.lang.Specification

class ReviewServiceSpec extends Specification {

    ReviewRepository reviewRepository = Mock()
    ReviewMapper reviewMapper = Mock()
    BookingRepository bookingRepository = Mock()
    MasterRepository masterRepository = Mock()
    UserRepository userRepository = Mock()

    ReviewService reviewService = new ReviewService(
            reviewRepository,
            reviewMapper,
            bookingRepository,
            masterRepository,
            userRepository
    )

    // getAllReviews

    def "getAllReviews should return all reviews"() {
        given:
        def review = new ReviewEntity(id: 1L, rating: 5)
        def responseDto = new ReviewResponseDto(id: 1L, rating: 5)

        reviewRepository.findAll() >> [review]
        reviewMapper.toReviewResponseDto(review) >> responseDto

        when:
        def result = reviewService.getAllReviews()

        then:
        result.size() == 1
        result[0].rating == 5
    }

    // findById

    def "findById should return review when found"() {
        given:
        def review = new ReviewEntity(id: 1L, rating: 4)
        def responseDto = new ReviewResponseDto(id: 1L, rating: 4)

        reviewRepository.findById(1L) >> Optional.of(review)
        reviewMapper.toReviewResponseDto(review) >> responseDto

        when:
        def result = reviewService.findById(1L)

        then:
        result.id == 1L
        result.rating == 4
    }

    def "findById should throw ResourceNotFoundException when not found"() {
        given:
        reviewRepository.findById(1L) >> Optional.empty()

        when:
        reviewService.findById(1L)

        then:
        thrown(ResourceNotFoundException)
    }

    // create

    def "create should save review and update master rating"() {
        given:
        def requestDto = new ReviewRequestDto(
                bookingId: 1L,
                masterId: 2L,
                userId: 3L,
                rating: 5,
                comment: "Great service"
        )
        def user = new UserEntity(id: 3L)
        def master = new MasterEntity(id: 2L)
        def booking = new BookingEntity(
                id: 1L,
                enumStatus: EnumStatus.COMPLETED,
                user: user,
                master: master
        )
        def newReview = new ReviewEntity(rating: 5, comment: "Great service")
        def savedReview = new ReviewEntity(id: 10L, rating: 5)
        def existingReview = new ReviewEntity(id: 9L, rating: 4)
        def responseDto = new ReviewResponseDto(id: 10L, rating: 5)

        bookingRepository.findById(1L) >> Optional.of(booking)
        masterRepository.findById(2L) >> Optional.of(master)
        userRepository.findById(3L) >> Optional.of(user)
        reviewRepository.existsByBookingId(1L) >> false
        reviewMapper.toReviewEntity(requestDto) >> newReview
        reviewRepository.save(newReview) >> savedReview
        reviewRepository.findByMasterId(2L) >> [existingReview, savedReview]
        reviewMapper.toReviewResponseDto(savedReview) >> responseDto

        when:
        def result = reviewService.create(requestDto)

        then:
        result.id == 10L
        newReview.createdAt != null
        master.rating == BigDecimal.valueOf(4.5)
        1 * masterRepository.save(master)
    }

    def "create should throw BadRequestException when rating is invalid"() {
        given:
        def requestDto = new ReviewRequestDto(rating: invalidRating)

        when:
        reviewService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * reviewRepository.save(_)

        where:
        invalidRating << [null, 0, 6]
    }

    def "create should throw ResourceNotFoundException when booking not found"() {
        given:
        def requestDto = new ReviewRequestDto(bookingId: 1L, rating: 5)
        bookingRepository.findById(1L) >> Optional.empty()

        when:
        reviewService.create(requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    def "create should throw BadRequestException when booking is not completed"() {
        given:
        def requestDto = new ReviewRequestDto(bookingId: 1L, masterId: 2L, userId: 3L, rating: 5)
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.PENDING)

        bookingRepository.findById(1L) >> Optional.of(booking)
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(3L) >> Optional.of(new UserEntity(id: 3L))

        when:
        reviewService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * reviewRepository.save(_)
    }

    def "create should throw AlreadyExistsException when review already exists for booking"() {
        given:
        def requestDto = new ReviewRequestDto(bookingId: 1L, masterId: 2L, userId: 3L, rating: 5)
        def booking = new BookingEntity(id: 1L, enumStatus: EnumStatus.COMPLETED)

        bookingRepository.findById(1L) >> Optional.of(booking)
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(3L) >> Optional.of(new UserEntity(id: 3L))
        reviewRepository.existsByBookingId(1L) >> true

        when:
        reviewService.create(requestDto)

        then:
        thrown(AlreadyExistsException)
        0 * reviewRepository.save(_)
    }

    def "create should throw BadRequestException when booking does not belong to user"() {
        given:
        def requestDto = new ReviewRequestDto(bookingId: 1L, masterId: 2L, userId: 3L, rating: 5)
        def booking = new BookingEntity(
                id: 1L,
                enumStatus: EnumStatus.COMPLETED,
                user: new UserEntity(id: 99L),
                master: new MasterEntity(id: 2L)
        )

        bookingRepository.findById(1L) >> Optional.of(booking)
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(3L) >> Optional.of(new UserEntity(id: 3L))
        reviewRepository.existsByBookingId(1L) >> false

        when:
        reviewService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * reviewRepository.save(_)
    }

    def "create should throw BadRequestException when booking does not belong to master"() {
        given:
        def requestDto = new ReviewRequestDto(bookingId: 1L, masterId: 2L, userId: 3L, rating: 5)
        def booking = new BookingEntity(
                id: 1L,
                enumStatus: EnumStatus.COMPLETED,
                user: new UserEntity(id: 3L),
                master: new MasterEntity(id: 88L)
        )

        bookingRepository.findById(1L) >> Optional.of(booking)
        masterRepository.findById(2L) >> Optional.of(new MasterEntity(id: 2L))
        userRepository.findById(3L) >> Optional.of(new UserEntity(id: 3L))
        reviewRepository.existsByBookingId(1L) >> false

        when:
        reviewService.create(requestDto)

        then:
        thrown(BadRequestException)
        0 * reviewRepository.save(_)
    }

    // updateById

    def "updateById should update review and recalculate master rating"() {
        given:
        def requestDto = new ReviewRequestDto(rating: 3, comment: "Updated comment")
        def master = new MasterEntity(id: 2L)
        def existingReview = new ReviewEntity(id: 1L, rating: 5, comment: "Old", master: master)
        def responseDto = new ReviewResponseDto(id: 1L, rating: 3)

        reviewRepository.findById(1L) >> Optional.of(existingReview)
        reviewRepository.save(existingReview) >> existingReview
        reviewRepository.findByMasterId(2L) >> [existingReview]
        reviewMapper.toReviewResponseDto(existingReview) >> responseDto

        when:
        def result = reviewService.updateById(1L, requestDto)

        then:
        result.rating == 3
        existingReview.comment == "Updated comment"
        master.rating == BigDecimal.valueOf(3.0)
        1 * masterRepository.save(master)
    }

    def "updateById should throw BadRequestException when rating is invalid"() {
        given:
        def requestDto = new ReviewRequestDto(rating: invalidRating)

        when:
        reviewService.updateById(1L, requestDto)

        then:
        thrown(BadRequestException)
        0 * reviewRepository.save(_)

        where:
        invalidRating << [null, 0, 6]
    }

    def "updateById should throw ResourceNotFoundException when review not found"() {
        given:
        def requestDto = new ReviewRequestDto(rating: 4)
        reviewRepository.findById(1L) >> Optional.empty()

        when:
        reviewService.updateById(1L, requestDto)

        then:
        thrown(ResourceNotFoundException)
    }

    // deleteById

    def "deleteById should delete review and reset master rating to zero when no reviews remain"() {
        given:
        def master = new MasterEntity(id: 2L, rating: BigDecimal.valueOf(5.0))
        def review = new ReviewEntity(id: 1L, rating: 5, master: master)

        reviewRepository.findById(1L) >> Optional.of(review)
        reviewRepository.findByMasterId(2L) >> []

        when:
        reviewService.deleteById(1L)

        then:
        1 * reviewRepository.delete(review)
        master.rating == BigDecimal.ZERO
        1 * masterRepository.save(master)
    }

    def "deleteById should throw ResourceNotFoundException when review not found"() {
        given:
        reviewRepository.findById(1L) >> Optional.empty()

        when:
        reviewService.deleteById(1L)

        then:
        thrown(ResourceNotFoundException)
        0 * reviewRepository.delete(_)
    }
}