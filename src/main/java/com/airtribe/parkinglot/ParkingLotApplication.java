package com.airtribe.parkinglot;

import com.airtribe.parkinglot.domain.*;
import com.airtribe.parkinglot.service.ParkingLotService;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ParkingLotApplication {

    public static void main(String[] args) {

        // ---- Bootstrap ----
        Map<VehicleType, Integer> rates = new EnumMap<>(VehicleType.class);
        rates.put(VehicleType.MOTORCYCLE, 10);
        rates.put(VehicleType.CAR, 20);
        rates.put(VehicleType.BUS, 50);

        RateCard rateCard = new RateCard(rates);

        ParkingFloor floor0 = new ParkingFloor(0, List.of(
                new ParkingSpot("C1", 0, SpotType.CAR),
                new ParkingSpot("C2", 0, SpotType.CAR),
                new ParkingSpot("M1", 0, SpotType.MOTORCYCLE),
                new ParkingSpot("B1", 0, SpotType.BUS)
        ));

        ParkingLot parkingLot = new ParkingLot("LOT-1", List.of(floor0));
        ParkingLotService service = new ParkingLotService(parkingLot, rateCard);

        Scanner sc = new Scanner(System.in);

        // ---- Menu Loop ----
        while (true) {
            System.out.println("""       
                ==== Parking Lot Menu ====
                1. Check-in Vehicle
                2. Check-out Vehicle
                3. View Parking Status
                4. View Ticket Details
                5. Exit
                Enter choice:
                """);
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input. Enter a number.");
                continue;
            }

            try {
                switch (choice) {

                    case 1 -> {
                        System.out.print("Enter Vehicle Type (MOTORCYCLE/CAR/BUS): ");
                        VehicleType type = VehicleType.valueOf(sc.nextLine().toUpperCase());

                        System.out.print("Enter Registration Number: ");
                        String regNo = sc.nextLine();

                        Ticket ticket = service.checkIn(
                                new Vehicle(regNo, type),
                                Instant.now()
                        );

                        System.out.println("Vehicle Checked In");
                        System.out.println("Ticket ID : " + ticket.getId());
                        System.out.println("Spot ID   : " + ticket.getSpotId());
                    }

                    case 2 -> {
                        System.out.print("Enter Ticket ID: ");
                        String ticketId = sc.nextLine();

                        System.out.print("Enter Parking Duration (minutes): ");
                        long minutes = Long.parseLong(sc.nextLine());

                        Ticket ticket = service.getTicket(ticketId);
                        if (ticket == null) {
                            System.out.println("Ticket not found.");
                            break;
                        }

                        Instant exit = ticket.getEntryTime().plusSeconds(minutes * 60);
                        CheckoutReceipt receipt = service.checkOut(ticketId, exit);

                        System.out.println("Vehicle Checked Out");
                        System.out.println("Billed Hours : " + receipt.getBilledHours());
                        System.out.println("Total Fee   : " + receipt.getTotalFee());
                    }

                    case 3 -> {
                        System.out.println("Parking Lot Status:");
                        System.out.println("Total Available     : " + parkingLot.availableCount());
                        System.out.println("CAR Available       : " + parkingLot.availableCountBySpotType(SpotType.CAR));
                        System.out.println("MOTORCYCLE Available: " + parkingLot.availableCountBySpotType(SpotType.MOTORCYCLE));
                        System.out.println("BUS Available       : " + parkingLot.availableCountBySpotType(SpotType.BUS));
                    }

                    case 4 -> {
                        System.out.print("Enter Ticket ID: ");
                        String ticketId = sc.nextLine();

                        Ticket t = service.getTicket(ticketId);
                        if (t == null) {
                            System.out.println("Ticket not found.");
                            break;
                        }

                        System.out.println("Ticket Details:");
                        System.out.println("Vehicle No : " + t.getVehicle().getRegistrationNumber());
                        System.out.println("Type       : " + t.getVehicle().getType());
                        System.out.println("Spot ID    : " + t.getSpotId());
                        System.out.println("Entry Time : " + t.getEntryTime());
                        System.out.println("Exit Time  : " + t.getExitTime());
                        System.out.println("Status     : " + t.getStatus());
                    }

                    case 5 -> {
                        System.out.println("Exiting Parking Lot System.");
                        return;
                    }

                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
