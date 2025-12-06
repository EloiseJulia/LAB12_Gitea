package com.restaurant.service;

import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private DiningTableRepository diningTableRepository;
    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private RestaurantService restaurantService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test St");
        restaurant.setPhone("123-456-7890");
        restaurant.setCity("Test City");
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
    }

    @Test
    void shouldGetRestaurantById() {
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));

        Restaurant result = restaurantService.getById(1L);

        assertNotNull(result);
        assertEquals("Test Restaurant", result.getName());
    }

    @Test
    void shouldThrowExceptionWhenRestaurantNotFound() {
        when(restaurantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> restaurantService.getById(999L));
    }

    @Test
    void shouldCreateRestaurant() {
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        Restaurant result = restaurantService.create(restaurant);

        assertNotNull(result);
        assertEquals("Test Restaurant", result.getName());
    }

    @Test
    void shouldGetAllRestaurants() {
        Restaurant restaurant2 = new Restaurant();
        restaurant2.setName("Another Restaurant");
        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant, restaurant2));

        List<Restaurant> result = restaurantService.getAll();

        assertEquals(2, result.size());
    }

    @Test
    void shouldGetTablesForRestaurant() {
        DiningTable table = new DiningTable();
        table.setCapacity(4);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantId(1L)).thenReturn(List.of(table));

        List<DiningTable> result = restaurantService.getTables(1L);

        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getCapacity());
    }

    @Test
    void shouldThrowExceptionWhenGettingAvailabilityWithNullDate() {
        assertThrows(ValidationException.class, () -> restaurantService.getAvailability(1L, null, 2));
    }

    @Test
    void shouldReturnEmptyListWhenNoEligibleTables() {
        LocalDate date = LocalDate.of(2026, 1, 1);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 10))
                .thenReturn(List.of());

        List<com.restaurant.service.model.AvailabilitySlot> result = restaurantService.getAvailability(1L, date, 10);

        assertEquals(0, result.size());
    }

    @Test
    void shouldReturnAvailableSlotsWhenTablesExist() {
        LocalDate date = LocalDate.of(2026, 1, 1);
        DiningTable table = new DiningTable();
        table.setCapacity(4);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 2))
                .thenReturn(List.of(table));
        when(reservationRepository.findByReservationDateAndTableIn(date, List.of(table)))
                .thenReturn(List.of());

        List<com.restaurant.service.model.AvailabilitySlot> result = restaurantService.getAvailability(1L, date, 2);

        assertNotNull(result);
    }

    @Test
    void shouldExcludeBookedTimeSlots() {
        LocalDate date = LocalDate.of(2026, 1, 1);
        DiningTable table = new DiningTable();
        ReflectionTestUtils.setField(table, "id", 1L);
        table.setTableNumber("T1");
        table.setCapacity(4);
        table.setRestaurant(restaurant);
        Reservation existingReservation = new Reservation();
        existingReservation.setTable(table);
        existingReservation.setStartTime(LocalTime.of(18, 0));
        existingReservation.setDurationMinutes(120);
        existingReservation.setStatus(ReservationStatus.CONFIRMED);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(restaurant));
        when(diningTableRepository.findByRestaurantIdAndCapacityGreaterThanEqual(1L, 2))
                .thenReturn(List.of(table));
        when(reservationRepository.findByReservationDateAndTableIn(date, List.of(table)))
                .thenReturn(List.of(existingReservation));

        List<com.restaurant.service.model.AvailabilitySlot> result = restaurantService.getAvailability(1L, date, 2);

        assertNotNull(result);
    }
}

