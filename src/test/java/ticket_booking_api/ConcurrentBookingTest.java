package ticket_booking_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ConcurrentBookingTest {

    @Autowired
    EventRepository eventRepository;

    @Autowired
    BookingService bookingService;

    @Autowired
    BookingRepository bookingRepository;

    @Test
    void thirtyRequestsForTenSeatsNeverOversell() throws Exception {
        Event event = new Event();
        event.setName("Race Test");
        event.setCity("Delhi");
        event.setEventTime(LocalDateTime.now().plusDays(30));
        event.setTicketPrice(1000);
        event.setTotalSeats(10);
        event.setAvailableSeats(10);
        Long eventId = eventRepository.save(event).getId();

        int threads = 30;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    bookingService.book(eventId, "User", 1);
                    success.incrementAndGet();
                } catch (Exception e) {
                    failed.incrementAndGet();
                }
            });
        }

        ready.await();
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        Event after = eventRepository.findById(eventId).orElseThrow();
        System.out.println("RESULT: success=" + success.get()
                + " failed=" + failed.get()
                + " availableSeats=" + after.getAvailableSeats());

        assertEquals(10, success.get(), "exactly 10 bookings should succeed");
        assertEquals(0, after.getAvailableSeats());
        assertEquals(10, bookingRepository.findByEventId(eventId).size());
    }
}