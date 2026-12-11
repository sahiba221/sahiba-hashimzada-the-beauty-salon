package com.example.thebeautysalon.service;

import com.example.thebeautysalon.dto.request.ReviewRequestDto;
import com.example.thebeautysalon.dto.response.ReviewResponseDto;
import com.example.thebeautysalon.entity.BookingEntity;
import com.example.thebeautysalon.entity.MasterEntity;
import com.example.thebeautysalon.entity.ReviewEntity;
import com.example.thebeautysalon.entity.UserEntity;
import com.example.thebeautysalon.enums.EnumStatus;
import com.example.thebeautysalon.exception.BadRequestException;
import com.example.thebeautysalon.exception.ResourceNotFoundException;
import com.example.thebeautysalon.mapper.ReviewMapper;
import com.example.thebeautysalon.repository.BookingRepository;
import com.example.thebeautysalon.repository.MasterRepository;
import com.example.thebeautysalon.repository.ReviewRepository;
import com.example.thebeautysalon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final BookingRepository bookingRepository;
    private final MasterRepository masterRepository;
    private final UserRepository userRepository;

    public List<ReviewResponseDto> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(reviewMapper::toReviewResponseDto).toList();
    }

    public ReviewResponseDto findById(Long id) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        return reviewMapper.toReviewResponseDto(review);
    }

    public ReviewResponseDto create(ReviewRequestDto requestDto) {
        if (requestDto.getRating() < 1 || requestDto.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5.");
        }

        BookingEntity booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        MasterEntity master = masterRepository.findById(requestDto.getMasterId())
                .orElseThrow(() -> new ResourceNotFoundException("Master not found."));
        UserEntity user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (booking.getEnumStatus() != EnumStatus.COMPLETED) {
            throw new BadRequestException("You can only review a completed booking.");
        }
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new BadRequestException("A review already exists for this booking.");
        }
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("This booking does not belong to the provided user.");
        }
        if (!booking.getMaster().getId().equals(master.getId())) {
            throw new BadRequestException("This booking does not belong to the provided master.");
        }

        ReviewEntity newReview = reviewMapper.toReviewEntity(requestDto);
        newReview.setBooking(booking);
        newReview.setMaster(master);
        newReview.setUser(user);
        newReview.setCreatedAt(LocalDateTime.now());

        reviewRepository.save(newReview);
        updateMasterRating(master);

        return reviewMapper.toReviewResponseDto(newReview);
    }

    public ReviewResponseDto updateById(Long id, ReviewRequestDto requestDto) {
        if (requestDto.getRating() < 1 || requestDto.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5.");
        }

        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));

        review.setRating(requestDto.getRating());
        review.setComment(requestDto.getComment());

        ReviewEntity updatedReview = reviewRepository.save(review);
        updateMasterRating(review.getMaster());

        return reviewMapper.toReviewResponseDto(updatedReview);
    }

    public void deleteById(Long id) {
        ReviewEntity review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));

        MasterEntity master = review.getMaster();
        reviewRepository.delete(review);
        updateMasterRating(master);
    }

    private void updateMasterRating(MasterEntity master) {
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
    }
}