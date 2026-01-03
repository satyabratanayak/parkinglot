package com.airtribe.parkinglot.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ParkingFloor {

    private final int level;
    private final List<ParkingSpot> spots;

    public ParkingFloor(int level, List<ParkingSpot> spots) {
        if (level < 0) throw new IllegalArgumentException("level cannot be negative");
        this.level = level;
        Objects.requireNonNull(spots, "spots cannot be null");
        this.spots = Collections.unmodifiableList(new ArrayList<>(spots));
    }

    public int getLevel() {
        return level;
    }

    public List<ParkingSpot> getSpots() {
        return spots;
    }

    public long availableCount() {
        return spots.stream().filter(s -> s.getStatus() == SpotStatus.AVAILABLE).count();
    }

    public long availableCountBySpotType(SpotType spotType) {
        Objects.requireNonNull(spotType, "spotType cannot be null");
        return spots.stream()
                .filter(s -> s.getStatus() == SpotStatus.AVAILABLE)
                .filter(s -> s.getSpotType() == spotType)
                .count();
    }

    public List<String> availableSpotIdsBySpotType(SpotType spotType) {
        Objects.requireNonNull(spotType, "spotType cannot be null");
        return spots.stream()
                .filter(s -> s.getStatus() == SpotStatus.AVAILABLE)
                .filter(s -> s.getSpotType() == spotType)
                .map(ParkingSpot::getId)
                .toList();
    }
}
