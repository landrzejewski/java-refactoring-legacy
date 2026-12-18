package pl.training.exercises.m4.ex05_delivery_sla.solution;

import java.time.LocalDate;

/**
 * Rozwiązanie: przesyłka sama ocenia spóźnienie, a czas doręczenia czyta z warunków usługi, na których ją
 * nadano. {@code ServiceLevel} jest niezmienny, więc nowy cennik przewoźnika nie zmienia przesyłek w drodze.
 */
public class Shipment {
    private final String id;
    private final Carrier carrier;
    private final LocalDate dispatchedAt;
    private final ServiceLevel serviceLevel;
    private LocalDate deliveredAt;

    public Shipment(String id, Carrier carrier, LocalDate dispatchedAt) {
        this.id = id;
        this.carrier = carrier;
        this.dispatchedAt = dispatchedAt;
        this.serviceLevel = carrier.serviceLevel();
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

    public int slaDays() {
        return serviceLevel.slaDays();
    }

    public void markDelivered(LocalDate deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    /** Doręczona (albo wciąż w drodze) po ostatnim dniu przewidzianym w warunkach usługi. */
    public boolean isLate(LocalDate today) {
        LocalDate deadline = dispatchedAt.plusDays(slaDays());
        LocalDate reference = deliveredAt != null ? deliveredAt : today;
        return reference.isAfter(deadline);
    }
}
