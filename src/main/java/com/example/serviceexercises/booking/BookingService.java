package com.example.serviceexercises.booking;

import com.example.serviceexercises.booking.dto.BookingRequest;
import com.example.serviceexercises.common.BusinessException;
import com.example.serviceexercises.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service layer for handling Flight Bookings.
 * <p>
 * Responsibilities:
 * - Validate flight seat availability.
 * - Orchestrate flight seat reservation + payment.
 * - Apply compensation logic (release seat + cancel booking on failure).
 * - Generate PNR for successful bookings.
 */
@Service
public class BookingService {

    // Repository to fetch/update Flight entities
    private final FlightRepository flightRepository;

    // Repository to persist Booking records
    private final BookingRepository bookingRepository;

    // External Payment client for charging payments
    private final PaymentClient paymentClient;

    // Constructor injection ensures dependencies are provided by Spring
    public BookingService(FlightRepository flightRepository,
                          BookingRepository bookingRepository,
                          PaymentClient paymentClient) {
        this.flightRepository = flightRepository;
        this.bookingRepository = bookingRepository;
        this.paymentClient = paymentClient;
    }

    /**
     * Creates a new flight booking.
     *
     * @param req BookingRequest DTO containing userId and flightId.
     * @return Persisted Booking with CONFIRMED status and generated PNR if successful.
     * <p>
     * Business Flow:
     * 1. Fetch flight (must exist).
     * 2. Validate seat availability.
     * 3. Create Booking with status = PENDING.
     * 4. Reserve seat in flight inventory.
     * 5. Call Payment Service to charge user.
     * 6. If payment fails → cancel booking + release seat (compensation).
     * 7. If payment succeeds → confirm booking + generate PNR.
     * <p>
     * Transactional Notes:
     * - @Transactional ensures all DB operations (Booking + Flight updates)
     * are committed together, or rolled back on exceptions.
     */
    @Transactional
    public Booking createBooking(BookingRequest req) {
        // Step 1: Fetch flight or throw exception if not found
        var flight = flightRepository.findById(req.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found"));

        // Step 2: Business rule — seat availability
        if (!flight.hasAvailableSeats()) {
            throw new BusinessException("No seats available");
        }

        // Step 3: Create new booking in "PENDING" state
        Booking booking = new Booking();
        booking.setFlightId(flight.getId());
        booking.setUserId(req.getUserId());
        booking.setStatus("PENDING");
        bookingRepository.save(booking);

        // Step 4: Reserve seat in the flight
        flight.reserveSeat();
        flightRepository.save(flight);

        // Step 5: Call external Payment service to charge booking
        boolean paymentOk = paymentClient.charge(booking.getId());

        // Step 6: If payment fails → cancel booking and release seat
        if (!paymentOk) {
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);

            flight.releaseSeat();
            flightRepository.save(flight);

            throw new BusinessException("Payment failed; booking cancelled");
        }

        // Step 7: If payment succeeds → confirm booking and generate PNR
        booking.setStatus("CONFIRMED");
        booking.setPnr(generatePnr());
        bookingRepository.save(booking);

        // Return confirmed booking
        return booking;
    }

    /**
     * Generates a random 8-character PNR (Passenger Name Record).
     * Uses UUID for uniqueness and converts substring to uppercase.
     */
    private String generatePnr() {
        return UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
