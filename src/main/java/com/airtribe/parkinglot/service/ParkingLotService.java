package com.airtribe.parkinglot.service;

import com.airtribe.parkinglot.domain.*;

import java.time.Instant;
import java.util.Objects;

public final class ParkingLotService {

    private final ParkingLot parkingLot;

    public ParkingLotService(ParkingLot parkingLot) {
        this.parkingLot = Objects.requireNonNull(parkingLot, "parkingLot cannot be null");
    }

    public ParkingLot getParkingLot() {
        return parkingLot;
    }

    /**
     * End-to-end check-in:
     * 1) find available matching spot
     * 2) hold -> occupy
     * 3) create ticket
     */
    public Ticket checkIn(Vehicle vehicle, Instant entryTime) {
        Objects.requireNonNull(vehicle, "vehicle cannot be null");
        Objects.requireNonNull(entryTime, "entryTime cannot be null");

        ParkingSpot spot = findAvailableSpot(vehicle.getType());
        spot.hold();
        spot.occupy();

        return new Ticket(vehicle, spot.getId(), entryTime);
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
}
