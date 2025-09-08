package com.example.serviceexercises.shipment;

import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * ShipmentService:
 *  - Provides tracking information for shipments.
 *  - Uses local repository cache first.
 *  - Simulates external courier API calls with retry logic.
 *  - Falls back to default "temporarily unavailable" if API fails after retries.
 */
@Service
public class ShipmentService {

    // Repository for persisting and fetching Shipment entities
    private final ShipmentRepository repo;

    // Constructor-based injection (recommended for immutability)
    public ShipmentService(ShipmentRepository repo) {
        this.repo = repo;
    }

    /**
     * Track a shipment by its tracking ID.
     *
     * Flow:
     *  1. First check local repository cache.
     *  2. If not found, attempt simulated external API calls (up to 3 retries).
     *  3. If API succeeds, persist new shipment info and return it.
     *  4. If all retries fail, return a default "temporarily unavailable" response.
     *
     * @param trackingId The shipment tracking ID
     * @return TrackingInfo containing status and location
     */
    public TrackingInfo track(String trackingId) {
        // 1. Try to find existing shipment info in DB
        Optional<Shipment> c = repo.findByTrackingId(trackingId);

        // If found in DB, return cached tracking details immediately
        if (c.isPresent()) {
            return new TrackingInfo(c.get().getLastStatus(), c.get().getLastLocation());
        }

        // 2. Not found → simulate external API retry logic
        int attempts = 0;
        while (attempts < 3) { // max 3 retries
            attempts++;

            // Mock external API success/failure:
            // here success condition is just "trackingId length is even"
            boolean ok = trackingId.length() % 2 == 0;

            if (ok) {
                // Mocked successful API response
                String status = "In Transit";
                String loc = "Hub " + attempts; // pretend location changes on each retry

                // Persist new shipment info in DB
                Shipment s = new Shipment();
                s.setTrackingId(trackingId);
                s.setLastStatus(status);
                s.setLastLocation(loc);
                repo.save(s);

                // Return success tracking info
                return new TrackingInfo(status, loc);
            }
        }

        // 3. If all retries fail, return fallback response
        return new TrackingInfo("UNKNOWN", "Tracking info temporarily unavailable");
    }

    /**
     * DTO class for returning tracking info to API consumers.
     * Contains last known status and location.
     */
    public static class TrackingInfo {
        public String status;
        public String location;

        // Simple constructor
        public TrackingInfo(String s, String l) {
            this.status = s;
            this.location = l;
        }
    }
}
