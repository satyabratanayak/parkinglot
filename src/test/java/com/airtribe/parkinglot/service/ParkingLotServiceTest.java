package com.airtribe.parkinglot.service;

import com.airtribe.parkinglot.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotServiceTest {

    private static RateCard defaultRateCard() {
        Map<VehicleType, Integer> rates = new EnumMap<>(VehicleType.class);
        rates.put(VehicleType.MOTORCYCLE, 10);
        rates.put(VehicleType.CAR, 20);
        rates.put(VehicleType.BUS, 50);
        return new RateCard(rates);
    }

    @Test
    void checkIn_shouldAllocateSpotOccupyAndStoreTicket() {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingSpot c2 = new ParkingSpot("C2", 0, SpotType.CAR);

        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(c1, c2))
        ));

        ParkingLotService service = new ParkingLotService(lot, defaultRateCard());

        Vehicle car = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.now();

        long before = lot.availableCountBySpotType(SpotType.CAR);

        Ticket ticket = service.checkIn(car, entry);

        assertNotNull(ticket.getId());
        assertEquals("OD-02-AB-1234", ticket.getVehicle().getRegistrationNumber());
        assertEquals(VehicleType.CAR, ticket.getVehicle().getType());
        assertEquals(entry, ticket.getEntryTime());
        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());

        assertNotNull(service.getTicket(ticket.getId()));

        long after = lot.availableCountBySpotType(SpotType.CAR);
        assertEquals(before - 1, after);

        // The allocated spot must be occupied
        ParkingSpot allocated = ticket.getSpotId().equals("C1") ? c1 : c2;
        assertEquals(SpotStatus.OCCUPIED, allocated.getStatus());
    }

    @Test
    void checkOut_shouldCalculateFeeCloseTicketAndReleaseSpot() {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(c1))
        ));

        ParkingLotService service = new ParkingLotService(lot, defaultRateCard());

        Vehicle car = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.parse("2026-01-01T10:00:00Z");
        Ticket ticket = service.checkIn(car, entry);

        assertEquals(SpotStatus.OCCUPIED, c1.getStatus());
        assertEquals(0, lot.availableCountBySpotType(SpotType.CAR));

        // 61 minutes => ceil to 2 hours, CAR rate=20 => fee=40
        Instant exit = Instant.parse("2026-01-01T11:01:00Z");
        CheckoutReceipt receipt = service.checkOut(ticket.getId(), exit);

        assertEquals(ticket.getId(), receipt.getTicketId());
        assertEquals(2, receipt.getBilledHours());
        assertEquals(20, receipt.getHourlyRate());
        assertEquals(40, receipt.getTotalFee());

        Ticket stored = service.getTicket(ticket.getId());
        assertEquals(TicketStatus.CLOSED, stored.getStatus());
        assertEquals(exit, stored.getExitTime());

        assertEquals(SpotStatus.AVAILABLE, c1.getStatus());
        assertEquals(1, lot.availableCountBySpotType(SpotType.CAR));
    }

    @Test
    void checkOut_unknownTicket_shouldThrow() {
        ParkingLot lot = new ParkingLot("LOT-1", List.of(
                new ParkingFloor(0, List.of(new ParkingSpot("C1", 0, SpotType.CAR)))
        ));
        ParkingLotService service = new ParkingLotService(lot, defaultRateCard());

        assertThrows(IllegalArgumentException.class,
                () -> service.checkOut("missing", Instant.now()));
    }
}
