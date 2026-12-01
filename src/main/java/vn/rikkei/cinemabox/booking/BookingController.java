package vn.rikkei.cinemabox.booking;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.rikkei.cinemabox.common.NotEnoughSeatsException;
import vn.rikkei.cinemabox.common.PaymentFailedRuntimeException;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingDTO dto) {
        try {
            BookingResponse response = bookingService.createBooking(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (NotEnoughSeatsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("NOT_ENOUGH_SEATS");
        } catch (PaymentFailedRuntimeException e) {
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body("PAYMENT_FAILED");
        }
    }
}
