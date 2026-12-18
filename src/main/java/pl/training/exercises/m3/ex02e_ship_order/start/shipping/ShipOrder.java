package pl.training.exercises.m3.ex02e_ship_order.start.shipping;

import pl.training.exercises.m3.ex02e_ship_order.CourierHttp;
import pl.training.exercises.m3.ex02e_ship_order.Shipping;
import pl.training.exercises.m3.ex02e_ship_order.start.courier.DpdApiClient;
import pl.training.exercises.m3.ex02e_ship_order.start.courier.DpdShipment;

/** Reguły nadania paczki. Same tworzą klienta API kuriera i znają jego typy. */
public final class ShipOrder implements Shipping {
    private final DpdApiClient courier;

    public ShipOrder(CourierHttp http) {
        this.courier = new DpdApiClient(http);
    }

    @Override
    public String ship(String orderId, String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("address required");
        }
        DpdShipment shipment = courier.createShipment(orderId, address);
        return shipment.status().equals("OK")
                ? orderId + " SHIPPED " + shipment.waybill()
                : orderId + " FAILED " + shipment.error();
    }
}
