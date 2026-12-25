package ticket_booking_api;

public class InsufficientSeatsException extends RuntimeException {

    public InsufficientSeatsException(int requested, int available) {
        super("Requested " + requested + " seats but only " + available + " available");
    }
}