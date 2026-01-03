package com.airtribe.parkinglot.domain;

import java.util.Objects;

public final class ParkingSpot {

    private final String id;
    private final int floorLevel;
    private final SpotType spotType;

    private SpotStatus status;

    public ParkingSpot(String id, int floorLevel, SpotType spotType) {
        this.id = Objects.requireNonNull(id, "id cannot be null").trim();
        if (this.id.isEmpty()) {
            throw new IllegalArgumentException("id cannot be blank");
        }
        if (floorLevel < 0) {
            throw new IllegalArgumentException("floorLevel cannot be negative");
        }
        this.floorLevel = floorLevel;
        this.spotType = Objects.requireNonNull(spotType, "spotType cannot be null");
        this.status = SpotStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public int getFloorLevel() {
        return floorLevel;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public SpotStatus getStatus() {
        return status;
    }

    /**
     * Stage-1 policy: strict type match only.
     * Later we can extend to allow smaller vehicles to fit in larger spots.
     */
    public boolean canFit(VehicleType vehicleType) {
        Objects.requireNonNull(vehicleType, "vehicleType cannot be null");
        return spotType.name().equals(vehicleType.name());
    }

    public void hold() {
        if (status != SpotStatus.AVAILABLE) {
            throw new IllegalStateException("Spot must be AVAILABLE to hold. Current=" + status);
        }
        status = SpotStatus.HELD;
    }

    public void occupy() {
        if (status != SpotStatus.HELD) {
            throw new IllegalStateException("Spot must be HELD to occupy. Current=" + status);
        }
        status = SpotStatus.OCCUPIED;
    }

    public void release() {
        if (status == SpotStatus.AVAILABLE) {
            throw new IllegalStateException("Spot is already AVAILABLE");
        }
        status = SpotStatus.AVAILABLE;
    }
}
