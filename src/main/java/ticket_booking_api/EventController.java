package ticket_booking_api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventRepository repository;

    public EventController(EventRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Event> getAll() {
        return repository.findAll();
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
        repository.deleteById(id);
    }
}