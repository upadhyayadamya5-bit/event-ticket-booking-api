package ticket_booking_api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "city is required")
    private String city;

    @NotNull(message = "eventTime is required")
    private LocalDateTime eventTime;

    @Positive(message = "ticketPrice must be greater than 0")
    private double ticketPrice;

    @Min(value = 1, message = "totalSeats must be at least 1")
    private int totalSeats;

    private int availableSeats;

    @JsonIgnore
    private String secretInfo;

    @Version
    private Long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public LocalDateTime getEventTime() { return eventTime; }
    public void setEventTime(LocalDateTime eventTime) { this.eventTime = eventTime; }
    public double getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
    public String getSecretInfo() { return secretInfo; }
    public void setSecretInfo(String secretInfo) { this.secretInfo = secretInfo; }
    public boolean isHasSecret() { return secretInfo != null && !secretInfo.isBlank(); }
    public Long getVersion() { return version; }
}