package com.airtribe.parkinglot.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParkingSpotTest {

    @Test
    void constructor_initializesFieldsAndDefaultsToAvailable() {
        ParkingSpot spot = new ParkingSpot("C1", 1, SpotType.CAR);

        assertEquals("C1", spot.getId());
        assertEquals(1, spot.getFloorLevel());
        assertEquals(SpotType.CAR, spot.getSpotType());
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
    }

    @Test
    void canFit_strictTypeMatch() {
        ParkingSpot carSpot = new ParkingSpot("C1", 0, SpotType.CAR);

        assertTrue(carSpot.canFit(VehicleType.CAR));
        assertFalse(carSpot.canFit(VehicleType.MOTORCYCLE));
        assertFalse(carSpot.canFit(VehicleType.BUS));
    }

    @Test
    void lifecycle_availableToHeldToOccupiedToAvailable() {
        ParkingSpot spot = new ParkingSpot("M1", 0, SpotType.MOTORCYCLE);

        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());

        spot.hold();
        assertEquals(SpotStatus.HELD, spot.getStatus());

        spot.occupy();
        assertEquals(SpotStatus.OCCUPIED, spot.getStatus());

        spot.release();
        assertEquals(SpotStatus.AVAILABLE, spot.getStatus());
    }

    @Test
    void hold_shouldFailUnlessAvailable() {
        ParkingSpot spot = new ParkingSpot("B1", 2, SpotType.BUS);

        spot.hold();
        assertThrows(IllegalStateException.class, spot::hold);

        spot.occupy();
        assertThrows(IllegalStateException.class, spot::hold);
    }

    @Test
    void occupy_shouldFailUnlessHeld() {
        ParkingSpot spot = new ParkingSpot("C2", 1, SpotType.CAR);

        assertThrows(IllegalStateException.class, spot::occupy);

        spot.hold();
        assertDoesNotThrow(spot::occupy);

        spot.release();
        assertThrows(IllegalStateException.class, spot::occupy);
    }

    @Test
    void release_shouldFailIfAlreadyAvailable() {
        ParkingSpot spot = new ParkingSpot("M2", 0, SpotType.MOTORCYCLE);

        assertThrows(IllegalStateException.class, spot::release);

        spot.hold();
        assertDoesNotThrow(spot::release);

        spot.hold();
        spot.occupy();
        assertDoesNotThrow(spot::release);
    }
}
