package ticket_booking_api;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class BookingTransaction {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    public BookingTransaction(EventRepository eventRepository, BookingRepository bookingRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking bookOnce(Long eventId, String customerName, int seats) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        if (event.getAvailableSeats() < seats) {
            throw new InsufficientSeatsException(seats, event.getAvailableSeats());
        }

        event.setAvailableSeats(event.getAvailableSeats() - seats);
        eventRepository.save(event);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setCustomerName(customerName);
        booking.setSeats(seats);
        booking.setStatus(Booking.Status.CONFIRMED);
        booking.setBookedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }
}
