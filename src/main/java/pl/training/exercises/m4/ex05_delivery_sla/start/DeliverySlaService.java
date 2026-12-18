package pl.training.exercises.m4.ex05_delivery_sla.start;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Kontrola terminów doręczeń. Tu pracujesz. */
public class DeliverySlaService {

    public boolean isLate(Shipment shipment, LocalDate today) {
        if (shipment == null) {
            return false;
        }
        LocalDate deadline = shipment.dispatchedAt().plusDays(shipment.slaDays);
        LocalDate reference = shipment.deliveredAt() != null ? shipment.deliveredAt() : today;
        return reference.isAfter(deadline);
    }

    public List<String> lateShipments(List<Shipment> shipments, LocalDate today) {
        List<String> late = new ArrayList<>();
        for (Shipment shipment : shipments) {
            if (isLate(shipment, today)) {
                late.add(shipment.id() + " (" + shipment.carrier().id() + ")");
            }
        }
        return late;
    }
}
