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

    @Transactional
    public Booking cancelOnce(Long eventId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .filter(b -> b.getEvent().getId().equals(eventId))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new BookingAlreadyCancelledException(bookingId);
        }

        booking.setStatus(Booking.Status.CANCELLED);
        Event event = booking.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + booking.getSeats());
        return booking;
    }
}