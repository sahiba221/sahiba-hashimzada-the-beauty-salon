package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.entity.BookingEntity;
import com.example.thebeautysalon.entity.MasterEntity;
import com.example.thebeautysalon.entity.ReviewEntity;
import com.example.thebeautysalon.entity.UserEntity;
import com.example.thebeautysalon.enums.EnumStatus;
import com.example.thebeautysalon.exception.AlreadyExistsException;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.ReviewMapper;
import com.example.thebeautysalon.repository.BookingRepository;
import com.example.thebeautysalon.repository.MasterRepository;
import com.example.thebeautysalon.repository.ReviewRepository;
import com.example.thebeautysalon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final BookingRepository bookingRepository;
    private final MasterRepository masterRepository;
    private final UserRepository userRepository;

    public List<ReviewResponseDto> getAllReviews() {
        log.debug("Fetching all reviews");
        List<ReviewResponseDto> reviews = reviewRepository.findAll().stream()
                .map(reviewMapper::toReviewResponseDto).toList();
        log.debug("Fetched {} reviews", reviews.size());
        return reviews;
    }

    public ReviewResponseDto findById(Long id) {
        log.debug("Fetching review with id: {}", id);
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Review not found with id: {}", id);
                    return new ResourceNotFoundException("Review not found.");
                });
        return reviewMapper.toReviewResponseDto(review);
    }

    public ReviewResponseDto create(ReviewRequestDto requestDto) {
        log.info("Creating review for bookingId: {}, masterId: {}, userId: {}",
                requestDto.getBookingId(), requestDto.getMasterId(), requestDto.getUserId());

        if (requestDto.getRating() == null || requestDto.getRating() < 1 || requestDto.getRating() > 5) {
            log.warn("Failed to create review. Invalid rating: {}", requestDto.getRating());
            throw new BadRequestException("Rating must be between 1 and 5.");
        }

        BookingEntity booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> {
                    log.warn("Failed to create review. Booking not found with id: {}", requestDto.getBookingId());
                    return new ResourceNotFoundException("Booking not found.");
                });
        MasterEntity master = masterRepository.findById(requestDto.getMasterId())
                .orElseThrow(() -> {
                    log.warn("Failed to create review. Master not found with id: {}", requestDto.getMasterId());
                    return new ResourceNotFoundException("Master not found.");
                });
        UserEntity user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> {
                    log.warn("Failed to create review. User not found with id: {}", requestDto.getUserId());
                    return new ResourceNotFoundException("User not found.");
                });

        if (booking.getEnumStatus() != EnumStatus.COMPLETED) {
            log.warn("Failed to create review. Booking id: {} is not completed (status: {})",
                    booking.getId(), booking.getEnumStatus());
            throw new BadRequestException("You can only review a completed booking.");
        }
        if (reviewRepository.existsByBookingId(booking.getId())) {
            log.warn("Failed to create review. Review already exists for bookingId: {}", booking.getId());
            throw new AlreadyExistsException("A review already exists for this booking.");
        }
        if (!booking.getUser().getId().equals(user.getId())) {
            log.warn("Failed to create review. Booking id: {} does not belong to userId: {}",
                    booking.getId(), user.getId());
            throw new BadRequestException("This booking does not belong to the provided user.");
        }
        if (!booking.getMaster().getId().equals(master.getId())) {
            log.warn("Failed to create review. Booking id: {} does not belong to masterId: {}",
                    booking.getId(), master.getId());
            throw new BadRequestException("This booking does not belong to the provided master.");
        }

        ReviewEntity newReview = reviewMapper.toReviewEntity(requestDto);
        newReview.setBooking(booking);
        newReview.setMaster(master);
        newReview.setUser(user);
        newReview.setCreatedAt(LocalDateTime.now());

        ReviewEntity savedReview = reviewRepository.save(newReview);
        updateMasterRating(master);

        log.info("Successfully created review with id: {} for bookingId: {}", savedReview.getId(), booking.getId());
        return reviewMapper.toReviewResponseDto(savedReview);
    }

    public ReviewResponseDto updateById(Long id, ReviewRequestDto requestDto) {
        log.info("Updating review with id: {}", id);

        if (requestDto.getRating() == null || requestDto.getRating() < 1 || requestDto.getRating() > 5) {
            log.warn("Failed to update review id: {}. Invalid rating: {}", id, requestDto.getRating());
            throw new BadRequestException("Rating must be between 1 and 5.");
        }

        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to update. Review not found with id: {}", id);
                    return new ResourceNotFoundException("Review not found.");
                });

        review.setRating(requestDto.getRating());
        review.setComment(requestDto.getComment());

        ReviewEntity updatedReview = reviewRepository.save(review);
        updateMasterRating(review.getMaster());

        log.info("Successfully updated review with id: {}", id);
        return reviewMapper.toReviewResponseDto(updatedReview);
    }

    public void deleteById(Long id) {
        log.info("Deleting review with id: {}", id);
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Failed to delete. Review not found with id: {}", id);
                    return new ResourceNotFoundException("Review not found.");
                });

        MasterEntity master = review.getMaster();
        reviewRepository.delete(review);
        updateMasterRating(master);
        log.info("Successfully deleted review with id: {}", id);
    }

    private void updateMasterRating(MasterEntity master) {
        log.debug("Recalculating rating for masterId: {}", master.getId());
        List<ReviewEntity> reviews = reviewRepository.findByMasterId(master.getId());
        if (reviews.isEmpty()) {
            master.setRating(BigDecimal.ZERO);
        } else {
            int sum = 0;
            for (ReviewEntity r : reviews) {
                sum += r.getRating();
            }
            BigDecimal average = BigDecimal.valueOf(sum)
                    .divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
            master.setRating(average);
        }
        masterRepository.save(master);
        log.debug("Updated rating for masterId: {} to {}", master.getId(), master.getRating());
    }
}