package ticket_booking_api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record BookingRequest(
        @NotBlank(message = "customerName is required") String customerName,
        @Min(value = 1, message = "seats must be at least 1") int seats
) {
}