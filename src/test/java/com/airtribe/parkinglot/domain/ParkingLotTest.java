package com.airtribe.parkinglot.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotTest {

    @Test
    void parkingLot_shouldAggregateAvailabilityAcrossFloors() {
        ParkingFloor floor0 = new ParkingFloor(0, List.of(
                new ParkingSpot("C1", 0, SpotType.CAR),
                new ParkingSpot("C2", 0, SpotType.CAR),
                new ParkingSpot("M1", 0, SpotType.MOTORCYCLE)
        ));

        ParkingFloor floor1 = new ParkingFloor(1, List.of(
                new ParkingSpot("C3", 1, SpotType.CAR),
                new ParkingSpot("B1", 1, SpotType.BUS)
        ));

        ParkingLot lot = new ParkingLot("LOT-1", List.of(floor0, floor1));

        assertEquals(5, lot.availableCount());
        assertEquals(3, lot.availableCountBySpotType(SpotType.CAR));
        assertEquals(1, lot.availableCountBySpotType(SpotType.MOTORCYCLE));
        assertEquals(1, lot.availableCountBySpotType(SpotType.BUS));
    }

    @Test
    void availability_shouldUpdateWhenSpotsChangeState() {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingSpot c2 = new ParkingSpot("C2", 0, SpotType.CAR);

        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(c1, c2))
        ));

        assertEquals(2, lot.availableCountBySpotType(SpotType.CAR));

        c1.hold();
        assertEquals(1, lot.availableCountBySpotType(SpotType.CAR));

        c1.occupy();
        assertEquals(1, lot.availableCountBySpotType(SpotType.CAR));

        c1.release();
        assertEquals(2, lot.availableCountBySpotType(SpotType.CAR));
    }

    @Test
    void availableSpotIdsByVehicleType_shouldReturnAllMatchingAvailableSpotIds() {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingSpot c2 = new ParkingSpot("C2", 0, SpotType.CAR);
        ParkingSpot m1 = new ParkingSpot("M1", 0, SpotType.MOTORCYCLE);

        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(c1, c2, m1))
        ));

        assertEquals(List.of("C1", "C2"), lot.availableSpotIdsByVehicleType(VehicleType.CAR));

        c1.hold();
        assertEquals(List.of("C2"), lot.availableSpotIdsByVehicleType(VehicleType.CAR));
    }
}
