package ticket_booking_api;

import jakarta.validation.constraints.Min;

public record BookingRequest(
        @Min(value = 1, message = "seats must be at least 1") int seats
) {
}