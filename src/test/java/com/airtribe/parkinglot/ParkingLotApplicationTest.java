package com.airtribe.parkinglot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Smoke test to ensure application boots without errors.
 */
class ParkingLotApplicationTest {

    @Test
    void applicationStartsWithoutException() {
        assertDoesNotThrow(() ->
                ParkingLotApplication.main(new String[]{})
        );
    }
}
