package ticket_booking_api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/events/{id}/secret")
public class SecretController {

    private final EventRepository repository;

    public SecretController(EventRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Map<String, String> get(@PathVariable Long id) {
        Event event = find(id);
        return Map.of("secret", event.isHasSecret() ? event.getSecretInfo() : "No surprise yet");
    }

    @PutMapping
    public void set(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Event event = find(id);
        event.setSecretInfo(body.get("secret"));
        repository.save(event);
    }

    private Event find(Long id) {
        return repository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
    }
}
