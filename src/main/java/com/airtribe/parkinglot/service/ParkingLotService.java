package com.airtribe.parkinglot.service;

import com.airtribe.parkinglot.domain.*;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ParkingLotService {

    private final ParkingLot parkingLot;
    private final RateCard rateCard;

    // In-memory ticket store for now (still cherry-pickable)
    private final Map<String, Ticket> ticketsById = new HashMap<>();

    public ParkingLotService(ParkingLot parkingLot, RateCard rateCard) {
        this.parkingLot = Objects.requireNonNull(parkingLot, "parkingLot cannot be null");
        this.rateCard = Objects.requireNonNull(rateCard, "rateCard cannot be null");
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    public Ticket getTicket(String ticketId) {
        return ticketsById.get(ticketId);
    }

    /**
     * End-to-end check-in:
     * 1) find available matching spot
     * 2) hold -> occupy
     * 3) create ticket
     * 4) store ticket
     */
    public Ticket checkIn(Vehicle vehicle, Instant entryTime) {
        Objects.requireNonNull(vehicle, "vehicle cannot be null");
        Objects.requireNonNull(entryTime, "entryTime cannot be null");

        ParkingSpot spot = findAvailableSpot(vehicle.getType());
        spot.hold();
        spot.occupy();

        Ticket ticket = new Ticket(vehicle, spot.getId(), entryTime);
        ticketsById.put(ticket.getId(), ticket);
        return ticket;
    }

    /**
     * End-to-end checkout:
     * 1) lookup active ticket
     * 2) compute billed hours (ceil)
     * 3) compute fee using rate card
     * 4) close ticket
     * 5) release spot
     * 6) return receipt
     */
    public CheckoutReceipt checkOut(String ticketId, Instant exitTime) {
        Objects.requireNonNull(ticketId, "ticketId cannot be null");
        Objects.requireNonNull(exitTime, "exitTime cannot be null");

        Ticket ticket = ticketsById.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket not found: " + ticketId);
        }
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket is not ACTIVE: " + ticketId);
        }

        long billedHours = billedHours(ticket.getEntryTime(), exitTime);
        int hourlyRate = rateCard.hourlyRateFor(ticket.getVehicle().getType());
        long totalFee = billedHours * (long) hourlyRate;

        ticket.close(exitTime);

        ParkingSpot spot = findSpotById(ticket.getSpotId());
        spot.release();

        return new CheckoutReceipt(ticketId, billedHours, hourlyRate, totalFee);
    }

    private long billedHours(Instant entry, Instant exit) {
        if (exit.isBefore(entry)) {
            throw new IllegalArgumentException("exitTime cannot be before entryTime");
        }
        Duration duration = Duration.between(entry, exit);
        long minutes = duration.toMinutes();

        // ceil to next hour, minimum 1 hour
        long hours = (minutes + 59) / 60;
        return Math.max(1, hours);
    }

    private ParkingSpot findAvailableSpot(VehicleType vehicleType) {
        for (ParkingFloor floor : parkingLot.getFloors()) {
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.getStatus() == SpotStatus.AVAILABLE && spot.canFit(vehicleType)) {
                    return spot;
                }
            }
        }
        throw new IllegalStateException("No available spot for vehicleType=" + vehicleType);
    }

    private ParkingSpot findSpotById(String spotId) {
        for (ParkingFloor floor : parkingLot.getFloors()) {
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.getId().equals(spotId)) {
                    return spot;
                }
            }
        }
        throw new IllegalStateException("Spot not found: " + spotId);
    }
}
