package pl.training.exercises.m4.ex05_delivery_sla.start;

import java.time.LocalDate;

/** Przesyłka. Czas doręczenia jest kopiowany od przewoźnika przy nadaniu do publicznego pola. */
public class Shipment {
    private final String id;
    private final Carrier carrier;
    private final LocalDate dispatchedAt;
    private LocalDate deliveredAt;
    public int slaDays;

    public Shipment(String id, Carrier carrier, LocalDate dispatchedAt) {
        this.id = id;
        this.carrier = carrier;
        this.dispatchedAt = dispatchedAt;
        this.slaDays = carrier.serviceLevel().slaDays();
    }

    public String id() {
        return id;
    }

    public Carrier carrier() {
        return carrier;
    }

    public LocalDate dispatchedAt() {
        return dispatchedAt;
    }

    public LocalDate deliveredAt() {
        return deliveredAt;
    }

    public void markDelivered(LocalDate deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
