package com.example.Movie.service;

import com.example.Movie.dto.AddRatingRequest;
import com.example.Movie.dto.RatingResponse;
import com.example.Movie.exception.InvalidRatingException;
import com.example.Movie.exception.MovieNotFoundException;
import com.example.Movie.model.Movie;
import com.example.Movie.model.Rating;
import com.example.Movie.model.User;
import com.example.Movie.repository.MovieRepository;
import com.example.Movie.repository.RatingRepository;
import com.example.Movie.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@ActiveProfiles("test")
@Import(com.example.Movie.config.TestNoSecurityConfig.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private User testUser;
    private Rating testRating;
    private AddRatingRequest testRequest;

    @BeforeEach
    void setUp() {
        // Setup test data
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setDeleted(false);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setDeleted(false);

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setUser(testUser);
        testRating.setStars(5);
        testRating.setComment("Amazing movie!");
        testRating.setCreatedAt(LocalDateTime.now().minusHours(1));
        testRating.setDeleted(false);

        testRequest = new AddRatingRequest();
        testRequest.setMovieId(1L);
        testRequest.setUserId(1L);
        testRequest.setStars(5);
        testRequest.setComment("Test comment");

        // Setup security context for tests that need authentication
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testAddRating_Success() {
        // Arrange
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testUser));
        when(ratingRepository.existsByMovieIdAndUserIdAndDeletedFalse(1L, 1L)).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingResponse response = ratingService.addRating(testRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getMovieId());
        assertEquals("Inception", response.getMovieTitle());
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUserName());
        assertEquals(5, response.getStars());
        assertEquals("Amazing movie!", response.getComment());
        assertNotNull(response.getCreatedAt());
        
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(userRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(ratingRepository, times(1)).existsByMovieIdAndUserIdAndDeletedFalse(1L, 1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void testAddRating_MovieNotFound() {
        // Arrange
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(testRequest));
        
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(userRepository, never()).findByIdAndDeletedFalse(any());
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testAddRating_UserNotFound() {
        // Arrange
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> ratingService.addRating(testRequest));
        
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(userRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testAddRating_UserAlreadyRated() {
        // Arrange
        when(movieRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testMovie));
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(testUser));
        when(ratingRepository.existsByMovieIdAndUserIdAndDeletedFalse(1L, 1L)).thenReturn(true);

        // Act & Assert
        InvalidRatingException exception = assertThrows(InvalidRatingException.class,
                () -> ratingService.addRating(testRequest));
        assertEquals("User has already rated this movie", exception.getMessage());
        
        verify(movieRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(userRepository, times(1)).findByIdAndDeletedFalse(1L);
        verify(ratingRepository, times(1)).existsByMovieIdAndUserIdAndDeletedFalse(1L, 1L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testGetRatingsByMovieId_Success() {
        // Arrange
        Pageable pageable = Pageable.ofSize(10);
        Page<Rating> ratingPage = new PageImpl<>(Collections.singletonList(testRating), pageable, 1);
        
        when(movieRepository.existsByIdAndDeletedFalse(1L)).thenReturn(true);
        when(ratingRepository.findByMovieIdAndDeletedFalse(eq(1L), any(Pageable.class))).thenReturn(ratingPage);

        // Act
        Page<RatingResponse> responsePage = ratingService.getRatingsByMovieId(1L, pageable);

        // Assert
        assertNotNull(responsePage);
        assertEquals(1, responsePage.getTotalElements());
        
        RatingResponse response = responsePage.getContent().get(0);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getMovieId());
        assertEquals("Inception", response.getMovieTitle());
        assertEquals(5, response.getStars());
        
        verify(movieRepository, times(1)).existsByIdAndDeletedFalse(1L);
        verify(ratingRepository, times(1)).findByMovieIdAndDeletedFalse(eq(1L), any(Pageable.class));
    }

    @Test
    void testGetRatingsByMovieId_MovieNotFound() {
        // Arrange
        Pageable pageable = Pageable.ofSize(10);
        when(movieRepository.existsByIdAndDeletedFalse(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, 
                () -> ratingService.getRatingsByMovieId(1L, pageable));
        
        verify(movieRepository, times(1)).existsByIdAndDeletedFalse(1L);
        verify(ratingRepository, never()).findByMovieIdAndDeletedFalse(any(), any());
    }

    @Test
    void testGetMyRatings_Success() {
        // Arrange
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(testUser));
        when(ratingRepository.findByUserId(1L)).thenReturn(Collections.singletonList(testRating));

        // Act
        List<RatingResponse> responses = ratingService.getMyRatings();

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        
        RatingResponse response = responses.get(0);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getMovieId());
        assertEquals("Inception", response.getMovieTitle());
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUserName());
        assertEquals(5, response.getStars());
        
        verify(authentication, times(1)).getName();
        verify(userRepository, times(1)).findByUsernameAndDeletedFalse("testuser");
        verify(ratingRepository, times(1)).findByUserId(1L);
    }

    @Test
    void testGetMyRatings_UserNotFound() {
        // Arrange
        when(authentication.getName()).thenReturn("nonexistent");
        when(userRepository.findByUsernameAndDeletedFalse("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> ratingService.getMyRatings());
        
        verify(authentication, times(1)).getName();
        verify(userRepository, times(1)).findByUsernameAndDeletedFalse("nonexistent");
        verify(ratingRepository, never()).findByUserId(any());
    }

    @Test
    void testUpdateRating_Success() {
        // Arrange
        Long ratingId = 1L;
        AddRatingRequest updateRequest = new AddRatingRequest();
        updateRequest.setStars(4);
        updateRequest.setComment("Updated comment");

        when(ratingRepository.findById(ratingId)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("testuser");
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingResponse response = ratingService.updateRating(ratingId, updateRequest);

        // Assert
        assertNotNull(response);
        assertEquals(4, testRating.getStars());
        assertEquals("Updated comment", testRating.getComment());
        assertNotNull(testRating.getUpdatedAt());
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(authentication, times(1)).getName();
        verify(ratingRepository, times(1)).save(testRating);
    }

    @Test
    void testUpdateRating_NotFound() {
        // Arrange
        Long ratingId = 999L;
        when(ratingRepository.findById(ratingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, 
                () -> ratingService.updateRating(ratingId, testRequest));
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testUpdateRating_NotRatingOwner() {
        // Arrange
        Long ratingId = 1L;
        AddRatingRequest updateRequest = new AddRatingRequest();
        updateRequest.setStars(4);
        updateRequest.setComment("Updated comment");

        when(ratingRepository.findById(ratingId)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("differentuser");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> ratingService.updateRating(ratingId, updateRequest));
        assertEquals("You can only update your own ratings", exception.getMessage());
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(authentication, times(1)).getName();
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testDeleteRating_Success_ByOwner() {
        // Arrange
        Long ratingId = 1L;
        
        when(ratingRepository.findById(ratingId)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("testuser");
        
        // 使用 doReturn() 替代 when().thenReturn() 来解决泛型问题
        doReturn(Collections.emptyList()).when(authentication).getAuthorities();
        
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        ratingService.deleteRating(ratingId);

        // Assert
        assertTrue(testRating.getDeleted());
        assertNotNull(testRating.getDeletedAt());
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(authentication, times(1)).getName();
        verify(authentication, times(1)).getAuthorities();
        verify(ratingRepository, times(1)).save(testRating);
    }

    @Test
    void testDeleteRating_Success_ByAdmin() {
        // Arrange
        Long ratingId = 1L;
        
        when(ratingRepository.findById(ratingId)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("admin");
        
        // 使用 doReturn() 并明确指定类型
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        doReturn(authorities).when(authentication).getAuthorities();
        
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        ratingService.deleteRating(ratingId);

        // Assert
        assertTrue(testRating.getDeleted());
        assertNotNull(testRating.getDeletedAt());
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(authentication, times(1)).getName();
        verify(authentication, times(1)).getAuthorities();
        verify(ratingRepository, times(1)).save(testRating);
    }

    @Test
    void testDeleteRating_NotFound() {
        // Arrange
        Long ratingId = 999L;
        when(ratingRepository.findById(ratingId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> ratingService.deleteRating(ratingId));
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testDeleteRating_NotAuthorized() {
        // Arrange
        Long ratingId = 1L;
        
        when(ratingRepository.findById(ratingId)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("differentuser");
        
        // 使用 doReturn() 替代 when().thenReturn() 来解决泛型问题
        doReturn(Collections.emptyList()).when(authentication).getAuthorities();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> ratingService.deleteRating(ratingId));
        assertEquals("You can only delete your own ratings", exception.getMessage());
        
        verify(ratingRepository, times(1)).findById(ratingId);
        verify(authentication, times(1)).getName();
        verify(authentication, times(1)).getAuthorities();
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void testGetRecentRatings_Success() {
        // Arrange
        int limit = 5;
        Pageable pageable = Pageable.ofSize(limit);
        Page<Rating> ratingPage = new PageImpl<>(Collections.singletonList(testRating), pageable, 1);
        
        when(ratingRepository.findByCreatedAtAfter(any(LocalDateTime.class), eq(pageable)))
                .thenReturn(ratingPage);

        // Act
        List<RatingResponse> responses = ratingService.getRecentRatings(limit);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        
        RatingResponse response = responses.get(0);
        assertEquals(1L, response.getId());
        assertEquals(5, response.getStars());
        
        verify(ratingRepository, times(1)).findByCreatedAtAfter(any(LocalDateTime.class), eq(pageable));
    }

    @Test
    void testGetRatingStatistics_Success() {
        // Arrange
        Long movieId = 1L;
        List<Object[]> statistics = Arrays.asList(
                new Object[]{1, 10L},
                new Object[]{2, 5L},
                new Object[]{3, 8L},
                new Object[]{4, 15L},
                new Object[]{5, 12L}
        );
        
        when(ratingRepository.getRatingStatistics(movieId)).thenReturn(statistics);

        // Act
        List<Object[]> result = ratingService.getRatingStatistics(movieId);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(1, result.get(0)[0]); // 1 star
        assertEquals(10L, result.get(0)[1]); // 10 ratings
        verify(ratingRepository, times(1)).getRatingStatistics(movieId);
    }

    @Test
    void testConvertToResponse_Success() {
        // Arrange
        testRating.setMovie(testMovie);
        testRating.setUser(testUser);

        // Act (this tests the private method through a public method)
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        when(authentication.getName()).thenReturn("testuser");
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        AddRatingRequest updateRequest = new AddRatingRequest();
        updateRequest.setStars(4);
        updateRequest.setComment("Updated");
        
        RatingResponse response = ratingService.updateRating(1L, updateRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getMovieId());
        assertEquals("Inception", response.getMovieTitle());
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUserName());
        assertEquals(4, response.getStars());
        assertEquals("Updated", response.getComment());
    }

    @Test
    void testGetRecentRatings_ExcludesDeleted() {
        // Arrange
        int limit = 5;
        Pageable pageable = Pageable.ofSize(limit);
        
        Rating deletedRating = new Rating();
        deletedRating.setId(2L);
        deletedRating.setMovie(testMovie);
        deletedRating.setUser(testUser);
        deletedRating.setStars(1);
        deletedRating.setDeleted(true);
        
        List<Rating> ratings = Arrays.asList(testRating, deletedRating);
        Page<Rating> ratingPage = new PageImpl<>(ratings, pageable, 2);
        
        when(ratingRepository.findByCreatedAtAfter(any(LocalDateTime.class), eq(pageable)))
                .thenReturn(ratingPage);

        // Act
        List<RatingResponse> responses = ratingService.getRecentRatings(limit);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size()); // Should exclude deleted rating
        assertEquals(1L, responses.get(0).getId());
    }
}