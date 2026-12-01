package vn.rikkei.cinemabox.common;

public class PaymentFailedRuntimeException extends RuntimeException {
    public PaymentFailedRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
