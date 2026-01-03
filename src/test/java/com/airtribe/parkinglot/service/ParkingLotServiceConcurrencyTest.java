package com.airtribe.parkinglot.service;

import com.airtribe.parkinglot.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ParkingLotServiceConcurrencyTest {

    private static RateCard defaultRateCard() {
        Map<VehicleType, Integer> rates = new EnumMap<>(VehicleType.class);
        rates.put(VehicleType.MOTORCYCLE, 10);
        rates.put(VehicleType.CAR, 20);
        rates.put(VehicleType.BUS, 50);
        return new RateCard(rates);
    }

    @Test
    void concurrentCheckIn_singleSpot_onlyOneSucceeds() throws Exception {
        ParkingSpot c1 = new ParkingSpot("C1", 0, SpotType.CAR);
        ParkingLot lot = new ParkingLot("LOT-1", List.of(new ParkingFloor(0, List.of(c1))));
        ParkingLotService service = new ParkingLotService(lot, defaultRateCard());

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Callable<Ticket> task1 = () -> {
            startGate.await();
            return service.checkIn(new Vehicle("OD-01-AA-1111", VehicleType.CAR), Instant.now());
        };

        Callable<Ticket> task2 = () -> {
            startGate.await();
            return service.checkIn(new Vehicle("OD-02-BB-2222", VehicleType.CAR), Instant.now());
        };

        Future<Ticket> f1 = pool.submit(task1);
        Future<Ticket> f2 = pool.submit(task2);

        startGate.countDown();

        int success = 0;
        int failure = 0;

        for (Future<Ticket> f : List.of(f1, f2)) {
            try {
                Ticket t = f.get(3, TimeUnit.SECONDS);
                assertNotNull(t.getId());
                success++;
            } catch (ExecutionException e) {
                assertTrue(e.getCause() instanceof IllegalStateException);
                failure++;
            }
        }

        pool.shutdownNow();

        assertEquals(1, success);
        assertEquals(1, failure);
        assertEquals(SpotStatus.OCCUPIED, c1.getStatus());
        assertEquals(0, lot.availableCountBySpotType(SpotType.CAR));
    }

    @Test
    void concurrentCheckIn_multipleSpots_allocationIsUnique() throws Exception {
        List<ParkingSpot> carSpots = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            carSpots.add(new ParkingSpot("C" + i, 0, SpotType.CAR));
        }

        ParkingLot lot = new ParkingLot("LOT-1", List.of(new ParkingFloor(0, carSpots)));
        ParkingLotService service = new ParkingLotService(lot, defaultRateCard());

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);

        List<Callable<Ticket>> tasks = new ArrayList<>();
        for (int i = 1; i <= threads; i++) {
            final int idx = i;
            tasks.add(() -> {
                startGate.await();
                return service.checkIn(new Vehicle("OD-XX-" + idx, VehicleType.CAR), Instant.now());
            });
        }

        List<Future<Ticket>> futures = tasks.stream().map(pool::submit).toList();
        startGate.countDown();

        Set<String> allocatedSpotIds = new HashSet<>();
        for (Future<Ticket> f : futures) {
            Ticket t = f.get(3, TimeUnit.SECONDS);
            assertTrue(allocatedSpotIds.add(t.getSpotId()), "Duplicate spot allocated: " + t.getSpotId());
        }

        pool.shutdownNow();

        assertEquals(10, allocatedSpotIds.size());
        assertEquals(0, lot.availableCountBySpotType(SpotType.CAR));
    }
}
