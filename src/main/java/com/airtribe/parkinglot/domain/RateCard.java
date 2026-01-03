package com.airtribe.parkinglot.domain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class RateCard {

    private final Map<VehicleType, Integer> hourlyRate;

    public RateCard(Map<VehicleType, Integer> hourlyRate) {
        Objects.requireNonNull(hourlyRate, "hourlyRate cannot be null");
        this.hourlyRate = new EnumMap<>(VehicleType.class);
        this.hourlyRate.putAll(hourlyRate);
    }

    public int hourlyRateFor(VehicleType vehicleType) {
        Objects.requireNonNull(vehicleType, "vehicleType cannot be null");
        Integer rate = hourlyRate.get(vehicleType);
        if (rate == null) {
            throw new IllegalStateException("No hourly rate configured for " + vehicleType);
        }
        return rate;
    }
}
