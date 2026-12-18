package pl.training.exercises.m4.ex05_delivery_sla.solution;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m4.ex05_delivery_sla.Deliveries;

/** Moduł wysyłek. Nie zmieniaj konstruktora - używają go testy. */
public class ShippingModule implements Deliveries {
    private final Map<String, Carrier> carriers = new HashMap<>();
    private final Map<String, Shipment> shipments = new HashMap<>();
    private final DeliverySlaService sla = new DeliverySlaService();

    public ShippingModule() {
    }

    @Override
    public void addCarrier(String carrierId, int slaDays) {
        carriers.put(carrierId, new Carrier(carrierId, new ServiceLevel(slaDays)));
    }

    @Override
    public void changeSla(String carrierId, int slaDays) {
        carriers.get(carrierId).changeServiceLevel(new ServiceLevel(slaDays));
    }

    @Override
    public void dispatch(String shipmentId, String carrierId, LocalDate dispatchedAt) {
        shipments.put(shipmentId, new Shipment(shipmentId, carriers.get(carrierId), dispatchedAt));
    }

    @Override
    public void deliver(String shipmentId, LocalDate deliveredAt) {
        shipments.get(shipmentId).markDelivered(deliveredAt);
    }

    @Override
    public boolean isLate(String shipmentId, LocalDate today) {
        Shipment shipment = shipments.get(shipmentId);
        return shipment != null && shipment.isLate(today);
    }

    @Override
    public List<String> lateShipments(List<String> shipmentIds, LocalDate today) {
        return sla.lateShipments(shipmentIds.stream().map(shipments::get).toList(), today);
    }
}
