package pl.training.exercises.m4.ex05_delivery_sla.solution;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Rozwiązanie: zostaje tylko koordynacja listy. Ocena spóźnienia należy do przesyłki. */
public class DeliverySlaService {

    public List<String> lateShipments(List<Shipment> shipments, LocalDate today) {
        List<String> late = new ArrayList<>();
        for (Shipment shipment : shipments) {
            if (shipment != null && shipment.isLate(today)) {
                late.add(shipment.id() + " (" + shipment.carrier().id() + ")");
            }
        }
        return late;
    }
}
