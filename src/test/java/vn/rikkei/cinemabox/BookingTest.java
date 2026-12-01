package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Test
    @Transactional
    void paymentFailureRollbackTest() throws Exception {
        // Get a customer and showtime
        Customer customer = customerRepository.findById(1L).orElseThrow();
        Showtime showtime = showtimeRepository.findById(1L).orElseThrow();

        int initialAvailableSeats = showtime.getAvailableSeats();
        long initialBookingCount = bookingRepository.count();

        // Try to book with amount > 1,000,000 (will fail payment)
        // Assuming price is high enough or quantity is high enough to exceed 1M
        String requestBody = String.format(
                "{\"customerId\": %d, \"showtimeId\": %d, \"quantity\": 6}",
                customer.getId(), showtime.getId()
        );

        // This should fail with PAYMENT_FAILED (402)
        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isPaymentRequired());

        // Verify rollback: no new booking was created
        assertEquals(initialBookingCount, bookingRepository.count());

        // Verify rollback: available seats unchanged
        Showtime updatedShowtime = showtimeRepository.findById(showtime.getId()).orElseThrow();
        assertEquals(initialAvailableSeats, updatedShowtime.getAvailableSeats());
    }

    @Test
    @Transactional
    void successfulBookingTest() throws Exception {
        Customer customer = customerRepository.findById(1L).orElseThrow();
        Showtime showtime = showtimeRepository.findById(1L).orElseThrow();

        int initialAvailableSeats = showtime.getAvailableSeats();
        long initialBookingCount = bookingRepository.count();

        String requestBody = String.format(
                "{\"customerId\": %d, \"showtimeId\": %d, \"quantity\": 2}",
                customer.getId(), showtime.getId()
        );

        // Successful booking should return 201
        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customer.getId()))
                .andExpect(jsonPath("$.showtimeId").value(showtime.getId()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").exists());

        // Verify booking was created
        assertEquals(initialBookingCount + 1, bookingRepository.count());

        // Verify seats were deducted
        Showtime updatedShowtime = showtimeRepository.findById(showtime.getId()).orElseThrow();
        assertEquals(initialAvailableSeats - 2, updatedShowtime.getAvailableSeats());
    }

    @Test
    void notEnoughSeatsTest() throws Exception {
        Customer customer = customerRepository.findById(1L).orElseThrow();
        Showtime showtime = showtimeRepository.findById(1L).orElseThrow();

        // Try to book more than available seats
        String requestBody = String.format(
                "{\"customerId\": %d, \"showtimeId\": %d, \"quantity\": 100}",
                customer.getId(), showtime.getId()
        );

        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isConflict());
    }

    @Test
    void customerNotFoundTest() throws Exception {
        String requestBody = "{\"customerId\": 99999, \"showtimeId\": 1, \"quantity\": 2}";

        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void showtimeNotFoundTest() throws Exception {
        Customer customer = customerRepository.findById(1L).orElseThrow();
        String requestBody = String.format(
                "{\"customerId\": %d, \"showtimeId\": 99999, \"quantity\": 2}",
                customer.getId()
        );

        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationFailedTest() throws Exception {
        // quantity > 6 should fail validation
        String requestBody = "{\"customerId\": 1, \"showtimeId\": 1, \"quantity\": 7}";

        mvc.perform(post("/api/bookings")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
