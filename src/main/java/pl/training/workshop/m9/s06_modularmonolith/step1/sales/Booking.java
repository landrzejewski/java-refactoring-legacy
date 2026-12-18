package pl.training.workshop.m9.s06_modularmonolith.step1.sales;

import java.time.LocalDateTime;

/** Krok 1: przeniesione do modułu sprzedaży. Publiczne, bo korzystają z niego {@code LegacyDb} i raporty. */
public final class Booking {
    // status: 0 = NEW, 1 = PAID, 2 = USED, 3 = EXPIRED, 4 = CANCELLED
    private final String id;
    private final String screeningId;
    private final String email;
    private final String phone;
    private final String[] seats;
    private final String[] types;
    private final boolean web;
    private final double total;
    private final LocalDateTime createdAt;
    private final double ticketsSum;
    private int status;
    private String card;

    public Booking(String id, String screeningId, String email, String phone, String[] seats, String[] types,
            boolean web, double total, LocalDateTime createdAt, double ticketsSum) {
        this.id = id;
        this.screeningId = screeningId;
        this.email = email;
        this.phone = phone;
        this.seats = seats;
        this.types = types;
        this.web = web;
        this.total = total;
        this.createdAt = createdAt;
        this.ticketsSum = ticketsSum;
    }

    public String id() {
        return id;
    }

    public String screeningId() {
        return screeningId;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public String[] seats() {
        return seats;
    }

    public String[] types() {
        return types;
    }

    public boolean web() {
        return web;
    }

    public double total() {
        return total;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public double ticketsSum() {
        return ticketsSum;
    }

    public int status() {
        return status;
    }

    public void status(int status) {
        this.status = status;
    }

    public String card() {
        return card;
    }

    public void markPaid(String card) {
        this.status = 1;
        this.card = card;
    }
}
