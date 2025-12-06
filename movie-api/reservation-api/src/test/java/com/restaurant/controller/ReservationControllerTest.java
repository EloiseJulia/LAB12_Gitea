package com.restaurant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.entity.Customer;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Restaurant;
import com.restaurant.enums.ReservationStatus;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.restaurant.config.TestSecurityConfig;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@Transactional
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DiningTableRepository diningTableRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Restaurant restaurant;
    private DiningTable table;
    private Customer customer;

    @BeforeEach
    void setUp() {
        restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setAddress("123 Test St");
        restaurant.setPhone("123-456-7890");
        restaurant.setCity("Test City");
        restaurant.setOpeningTime(LocalTime.of(10, 0));
        restaurant.setClosingTime(LocalTime.of(22, 0));
        restaurant = restaurantRepository.save(restaurant);

        table = new DiningTable();
        table.setRestaurant(restaurant);
        table.setTableNumber("T1");
        table.setCapacity(4);
        table = diningTableRepository.save(table);

        customer = new Customer();
        customer.setFullName("Test Customer");
        customer.setEmail("test@example.com");
        customer = customerRepository.save(customer);
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void shouldCreateReservationSuccessfully() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                restaurant.getId(),
                table.getId(),
                customer.getId(),
                LocalDate.now().plusDays(1),
                LocalTime.of(18, 0),
                2
        );

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guestCount").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void shouldGetReservationById() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationDate(LocalDate.now().plusDays(1));
        reservation.setStartTime(LocalTime.of(18, 0));
        reservation.setDurationMinutes(120);
        reservation.setGuestCount(2);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation = reservationRepository.save(reservation);

        mockMvc.perform(get("/api/reservations/{id}", reservation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservation.getId()))
                .andExpect(jsonPath("$.guestCount").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void shouldRejectInvalidReservationRequest() throws Exception {
        CreateReservationRequest request = new CreateReservationRequest(
                restaurant.getId(),
                table.getId(),
                customer.getId(),
                null,
                LocalTime.of(18, 0),
                2
        );

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void shouldCancelReservation() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationDate(LocalDate.now().plusDays(1));
        reservation.setStartTime(LocalTime.of(18, 0));
        reservation.setDurationMinutes(120);
        reservation.setGuestCount(2);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation = reservationRepository.save(reservation);

        mockMvc.perform(post("/api/reservations/{id}/cancel", reservation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}

