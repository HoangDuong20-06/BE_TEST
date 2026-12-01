package vn.rikkei.cinemabox.booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.NotEnoughSeatsException;
import vn.rikkei.cinemabox.common.PaymentFailedRuntimeException;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.payment.PaymentFailedException;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final ShowtimeRepository showtimeRepository;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          ShowtimeRepository showtimeRepository,
                          PaymentGateway paymentGateway) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.showtimeRepository = showtimeRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public BookingResponse createBooking(BookingDTO dto) {
        // Validate customer exists
        if (!customerRepository.existsById(dto.customerId())) {
            throw new ResourceNotFoundException("Không tìm thấy khách hàng id=" + dto.customerId());
        }

        // Validate showtime exists and lock it for concurrency
        Showtime showtime = showtimeRepository.findByIdWithLock(dto.showtimeId());
        if (showtime == null) {
            throw new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + dto.showtimeId());
        }

        // Check available seats
        if (showtime.getAvailableSeats() < dto.quantity()) {
            throw new NotEnoughSeatsException("Suất chiếu không còn đủ ghế");
        }

        // Get customer for discount calculation
        Customer customer = customerRepository.findById(dto.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + dto.customerId()));

        // Calculate total amount with GOLD discount (20% off, rounded down)
        long baseAmount = showtime.getPrice() * dto.quantity();
        long totalAmount = baseAmount;
        if ("GOLD".equals(customer.getMemberLevel())) {
            totalAmount = baseAmount * 8 / 10; // 20% discount, rounded down
        }

        // Process payment
        String paymentRef;
        try {
            paymentRef = paymentGateway.charge(dto.customerId(), totalAmount);
        } catch (PaymentFailedException e) {
            throw new PaymentFailedRuntimeException("Thanh toán thất bại", e);
        }

        // Create and save booking
        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setQuantity(dto.quantity());
        booking.setTotalAmount(totalAmount);
        booking.setStatus("CONFIRMED");
        booking.setPaymentRef(paymentRef);

        Booking savedBooking = bookingRepository.save(booking);

        // Deduct available seats
        showtime.setAvailableSeats(showtime.getAvailableSeats() - dto.quantity());
        showtimeRepository.save(showtime);

        return BookingResponse.from(savedBooking);
    }
}
