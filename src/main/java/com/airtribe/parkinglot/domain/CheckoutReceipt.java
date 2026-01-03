package com.airtribe.parkinglot.domain;

import java.time.Duration;
import java.util.Objects;

public final class CheckoutReceipt {

    private final String ticketId;
    private final long billedHours;
    private final int hourlyRate;
    private final long totalFee;

    public CheckoutReceipt(String ticketId, long billedHours, int hourlyRate, long totalFee) {
        this.ticketId = Objects.requireNonNull(ticketId, "ticketId cannot be null");
        this.billedHours = billedHours;
        this.hourlyRate = hourlyRate;
        this.totalFee = totalFee;
    }

    public String getTicketId() {
        return ticketId;
    }

    public long getBilledHours() {
        return billedHours;
    }

    public int getHourlyRate() {
        return hourlyRate;
    }

    public long getTotalFee() {
        return totalFee;
    }
}
