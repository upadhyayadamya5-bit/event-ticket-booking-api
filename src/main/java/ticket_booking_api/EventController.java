package ticket_booking_api;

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

    @PostMapping
    public Event create(@RequestBody Event event) {
        event.setAvailableSeats(event.getTotalSeats());
        return repository.save(event);
    }
}