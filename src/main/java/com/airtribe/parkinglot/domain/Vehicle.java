package com.airtribe.parkinglot.domain;

import java.util.Objects;

public final class Vehicle {

    private final String registrationNumber;
    private final VehicleType type;

    public Vehicle(String registrationNumber, VehicleType type) {
        this.registrationNumber = Objects.requireNonNull(registrationNumber, "registrationNumber cannot be null").trim();
        if (this.registrationNumber.isEmpty()) {
            throw new IllegalArgumentException("registrationNumber cannot be blank");
        }
        this.type = Objects.requireNonNull(type, "type cannot be null");
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getType() {
        return type;
    }
}
