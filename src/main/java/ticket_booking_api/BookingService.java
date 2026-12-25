package ticket_booking_api;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.stereotype.Service;

@Service
public class BookingService {

    private static final int MAX_ATTEMPTS = 20;

    private final BookingTransaction bookingTransaction;

    public BookingService(BookingTransaction bookingTransaction) {
        this.bookingTransaction = bookingTransaction;
    }

    public Booking book(Long eventId, String customerName, int seats) {
        ConcurrencyFailureException lastFailure = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return bookingTransaction.bookOnce(eventId, customerName, seats);
            } catch (ConcurrencyFailureException e) {
                lastFailure = e;
            }
        }
        throw lastFailure;
    }
}