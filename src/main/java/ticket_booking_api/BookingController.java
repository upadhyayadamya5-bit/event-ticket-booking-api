package ticket_booking_api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking book(@PathVariable Long eventId, @Valid @RequestBody BookingRequest request,
                        Authentication auth) {
        return bookingService.book(eventId, auth.getName(), request.seats());
    }

    @GetMapping
    public List<Booking> list(@PathVariable Long eventId) {
        return bookingRepository.findByEventId(eventId);
    }

    @DeleteMapping("/{bookingId}")
    public Booking cancel(@PathVariable Long eventId, @PathVariable Long bookingId,
                          Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        bookingRepository.findById(bookingId)
                .filter(b -> isAdmin || b.getCustomerName().equals(auth.getName()))
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        return bookingService.cancel(eventId, bookingId);
    }
}