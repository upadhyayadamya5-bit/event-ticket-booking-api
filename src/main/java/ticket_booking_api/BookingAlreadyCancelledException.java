package ticket_booking_api;

public class BookingAlreadyCancelledException extends RuntimeException {

    public BookingAlreadyCancelledException(Long id) {
        super("Booking " + id + " is already cancelled");
    }
}
