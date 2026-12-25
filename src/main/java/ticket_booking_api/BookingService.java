package ticket_booking_api;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
public class BookingService {

    private static final int MAX_ATTEMPTS = 20;

    private final BookingTransaction bookingTransaction;

    public BookingService(BookingTransaction bookingTransaction) {
        this.bookingTransaction = bookingTransaction;
    }

    public Booking book(Long eventId, String customerName, int seats) {
        return withRetry(() -> bookingTransaction.bookOnce(eventId, customerName, seats));
    }

    public Booking cancel(Long eventId, Long bookingId) {
        return withRetry(() -> bookingTransaction.cancelOnce(eventId, bookingId));
    }

    private Booking withRetry(Supplier<Booking> action) {
        ConcurrencyFailureException lastFailure = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return action.get();
            } catch (ConcurrencyFailureException e) {
                lastFailure = e;
            }
        }
        throw lastFailure;
    }
}