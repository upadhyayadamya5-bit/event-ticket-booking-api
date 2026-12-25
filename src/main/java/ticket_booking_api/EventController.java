package ticket_booking_api;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository repository;
    private final BookingRepository bookingRepository;

    public EventController(EventRepository repository, BookingRepository bookingRepository) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping
    public PagedModel<Event> getAll(
            @RequestParam(defaultValue = "") String city,
            @PageableDefault(size = 10, sort = "eventTime") Pageable pageable) {
        return new PagedModel<>(repository.findByCityContainingIgnoreCase(city, pageable));
    }

    @GetMapping("/{id}")
    public Event getOne(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Valid @RequestBody Event event) {
        event.setAvailableSeats(event.getTotalSeats());
        return repository.save(event);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable Long id, @Valid @RequestBody Event updated) {
        Event existing = repository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        existing.setName(updated.getName());
        existing.setCity(updated.getCity());
        existing.setEventTime(updated.getEventTime());
        existing.setTicketPrice(updated.getTicketPrice());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new EventNotFoundException(id);
        }
        if (bookingRepository.existsByEventId(id)) {
            throw new EventHasBookingsException(id);
        }
        repository.deleteById(id);
    }
}