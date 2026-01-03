package com.airtribe.parkinglot.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ParkingLot {

    private final String id;
    private final List<ParkingFloor> floors;

    public ParkingLot(String id, List<ParkingFloor> floors) {
        this.id = Objects.requireNonNull(id, "id cannot be null").trim();
        if (this.id.isEmpty()) throw new IllegalArgumentException("id cannot be blank");
        Objects.requireNonNull(floors, "floors cannot be null");
        this.floors = Collections.unmodifiableList(new ArrayList<>(floors));
    }

    public String getId() {
        return id;
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    public long availableCount() {
        return floors.stream().mapToLong(ParkingFloor::availableCount).sum();
    }

    public long availableCountBySpotType(SpotType spotType) {
        Objects.requireNonNull(spotType, "spotType cannot be null");
        return floors.stream().mapToLong(f -> f.availableCountBySpotType(spotType)).sum();
    }

    public List<String> availableSpotIdsByVehicleType(VehicleType vehicleType) {
        Objects.requireNonNull(vehicleType, "vehicleType cannot be null");
        SpotType spotType = SpotType.valueOf(vehicleType.name()); // strict mapping for now
        return floors.stream()
                .flatMap(f -> f.availableSpotIdsBySpotType(spotType).stream())
                .toList();
    }
}
