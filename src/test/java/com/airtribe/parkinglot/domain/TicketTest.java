package com.airtribe.parkinglot.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TicketTest {

    @Test
    void ticketCreation_setsActiveAndStoresCoreFields() {
        Vehicle vehicle = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.now();

        Ticket ticket = new Ticket(vehicle, "C1", entry);

        assertNotNull(ticket.getId());
        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());
        assertEquals(vehicle, ticket.getVehicle());
        assertEquals("C1", ticket.getSpotId());
        assertEquals(entry, ticket.getEntryTime());
        assertNull(ticket.getExitTime());
        assertEquals("OD-02-AB-1234", ticket.getVehicle().getRegistrationNumber());
        assertEquals(VehicleType.CAR, ticket.getVehicle().getType());

    }

    @Test
    void closeTicket_setsExitTimeAndClosedStatus() {
        Vehicle vehicle = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.now();
        Instant exit = entry.plusSeconds(3600);

        Ticket ticket = new Ticket(vehicle, "C1", entry);
        ticket.close(exit);

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
        assertEquals(exit, ticket.getExitTime());
    }

    @Test
    void closeTicket_withExitBeforeEntry_throws() {
        Vehicle vehicle = new Vehicle("OD-02-AB-1234", VehicleType.CAR);
        Instant entry = Instant.now();
        Instant exit = entry.minusSeconds(10);

        Ticket ticket = new Ticket(vehicle, "C1", entry);
        assertThrows(IllegalArgumentException.class, () -> ticket.close(exit));
    }
}
