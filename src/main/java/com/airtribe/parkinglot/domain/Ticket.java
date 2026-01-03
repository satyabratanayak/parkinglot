package com.airtribe.parkinglot.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Ticket {

    private final String id;
    private final Vehicle vehicle;
    private final String spotId;
    private final Instant entryTime;

    private TicketStatus status;
    private Instant exitTime;

    public Ticket(Vehicle vehicle, String spotId, Instant entryTime) {
        this.id = UUID.randomUUID().toString();
        this.vehicle = Objects.requireNonNull(vehicle, "vehicle cannot be null");

        this.spotId = Objects.requireNonNull(spotId, "spotId cannot be null").trim();
        if (this.spotId.isEmpty()) {
            throw new IllegalArgumentException("spotId cannot be blank");
        }

        this.entryTime = Objects.requireNonNull(entryTime, "entryTime cannot be null");
        this.status = TicketStatus.ACTIVE;
    }

    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getSpotId() {
        return spotId;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public void close(Instant exitTime) {
        Objects.requireNonNull(exitTime, "exitTime cannot be null");
        if (status != TicketStatus.ACTIVE) {
            throw new IllegalStateException("Ticket must be ACTIVE to close. Current=" + status);
        }
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("exitTime cannot be before entryTime");
        }
        this.exitTime = exitTime;
        this.status = TicketStatus.CLOSED;
    }
}
