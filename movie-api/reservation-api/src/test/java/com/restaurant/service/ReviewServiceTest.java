package com.restaurant.service;

import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.Review;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ReviewService reviewService;

    private Restaurant restaurant;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setOpeningTime(java.time.LocalTime.of(10, 0));
        restaurant.setClosingTime(java.time.LocalTime.of(22, 0));

        reservation = new Reservation();
        reservation.setStatus(ReservationStatus.COMPLETED);
        reservation.setRestaurant(restaurant);
    }

    @Test
    void shouldCreateReviewForCompletedReservation() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reviewRepository.findByReservation(reservation)).thenReturn(Optional.empty());
        when(reviewRepository.findByRestaurantId(1L)).thenReturn(List.of());
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Review review = reviewService.createReview(1L, 1L, 5, "Great food!");

        assertNotNull(review);
        assertEquals(5, review.getRating());
        assertEquals("Great food!", review.getComment());
    }

    @Test
    void shouldThrowExceptionWhenReservationNotCompleted() {
        reservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        assertThrows(ConflictException.class, () -> reviewService.createReview(1L, 1L, 5, "Comment"));
    }

    @Test
    void shouldThrowExceptionWhenReservationNotFound() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReview(1L, 999L, 5, "Comment"));
    }

    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> reviewService.createReview(999L, 1L, 5, "Comment"));
    }

    @Test
    void shouldThrowExceptionWhenReservationDoesNotMatchRestaurant() {
        Restaurant differentRestaurant = new Restaurant();
        differentRestaurant.setName("Different Restaurant");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(restaurantRepository.findById(2L)).thenReturn(Optional.of(differentRestaurant));

        assertThrows(ConflictException.class, () -> reviewService.createReview(2L, 1L, 5, "Comment"));
    }

    @Test
    void shouldThrowExceptionWhenReviewAlreadyExists() {
        Review existingReview = new Review();
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reviewRepository.findByReservation(reservation)).thenReturn(Optional.of(existingReview));

        assertThrows(ConflictException.class, () -> reviewService.createReview(1L, 1L, 5, "Comment"));
    }

    @Test
    void shouldGetReviewsForRestaurant() {
        Review review1 = new Review();
        review1.setRating(5);
        Review review2 = new Review();
        review2.setRating(4);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reviewRepository.findByRestaurantId(1L)).thenReturn(List.of(review1, review2));

        List<Review> result = reviewService.getReviewsForRestaurant(1L);

        assertEquals(2, result.size());
    }

    @Test
    void shouldUpdateAverageRatingWhenCreatingReview() {
        Review existingReview = new Review();
        existingReview.setRating(4);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(reviewRepository.findByReservation(reservation)).thenReturn(Optional.empty());
        when(reviewRepository.findByRestaurantId(1L)).thenReturn(List.of(existingReview));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(invocation -> {
            Restaurant r = invocation.getArgument(0);
            assertEquals(4.5, r.getAverageRating());
            return r;
        });

        reviewService.createReview(1L, 1L, 5, "Comment");
    }
}

