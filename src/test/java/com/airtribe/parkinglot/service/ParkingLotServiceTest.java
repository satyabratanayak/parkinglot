package com.airtribe.parkinglot.service;

import com.airtribe.parkinglot.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotServiceTest {

    @Test
    void checkIn_shouldAllocateSpotOccupyAndReturnTicket() {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingSpot c2 = new ParkingSpot("C2", 0, SpotType.CAR);
        ParkingSpot m1 = new ParkingSpot("M1", 0, SpotType.MOTORCYCLE);

        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(c1, c2, m1))
        ));

        ParkingLotService service = new ParkingLotService(lot);

        Vehicle car = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.now();

        long before = lot.availableCountBySpotType(SpotType.CAR);

        Ticket ticket = service.checkIn(car, entry);

        assertNotNull(ticket.getId());
        assertEquals("OD-02-AB-1234", ticket.getVehicle().getRegistrationNumber());
        assertEquals(VehicleType.CAR, ticket.getVehicle().getType());
        assertEquals(entry, ticket.getEntryTime());
        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());

        // ticket spot should be one of the car spots
        assertTrue(List.of("C1", "C2").contains(ticket.getSpotId()));

        // allocated spot becomes OCCUPIED
        ParkingSpot allocated = ticket.getSpotId().equals("C1") ? c1 : c2;
        assertEquals(SpotStatus.OCCUPIED, allocated.getStatus());

        // availability updated
        long after = lot.availableCountBySpotType(SpotType.CAR);
        assertEquals(before - 1, after);
    }

    @Test
    void checkIn_whenNoSpotAvailable_shouldThrow() {
        ParkingSpot onlyCarSpot = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(onlyCarSpot))
        ));
        ParkingLotService service = new ParkingLotService(lot);

        Vehicle car1 = new Vehicle("OD-01-AA-1111", VehicleType.CAR);
        Vehicle car2 = new Vehicle("OD-02-BB-2222", VehicleType.CAR);

        service.checkIn(car1, Instant.now());
        assertThrows(IllegalStateException.class, () -> service.checkIn(car2, Instant.now()));
    }
}
