package pl.training.exercises.m3.ex02e_ship_order.solution.courier;

import pl.training.exercises.m3.ex02e_ship_order.CourierHttp;
import pl.training.exercises.m3.ex02e_ship_order.solution.shipping.Booking;
import pl.training.exercises.m3.ex02e_ship_order.solution.shipping.CourierBooking;

/** Adapter API kuriera DPD: implementuje port reguł, format JSON zostaje tutaj. */
public final class DpdApiClient implements CourierBooking {
    private final CourierHttp http;

    public DpdApiClient(CourierHttp http) {
        this.http = http;
    }

    @Override
    public Booking book(String orderId, String address) {
        String response = http.post("/v1/shipments", "{\"ref\":\"" + orderId + "\",\"to\":\"" + address + "\"}");
        String[] parts = response.split(":", 2);
        return parts[0].equals("OK") ? new Booking(true, parts[1], null) : new Booking(false, null, parts[1]);
    }
}
