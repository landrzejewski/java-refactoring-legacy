package pl.training.exercises.m3.ex02e_ship_order.start.courier;

import pl.training.exercises.m3.ex02e_ship_order.CourierHttp;

/** Klient API kuriera DPD: format JSON i ścieżka to szczegół techniczny. */
public final class DpdApiClient {
    private final CourierHttp http;

    public DpdApiClient(CourierHttp http) {
        this.http = http;
    }

    public DpdShipment createShipment(String reference, String address) {
        String response = http.post("/v1/shipments", "{\"ref\":\"" + reference + "\",\"to\":\"" + address + "\"}");
        String[] parts = response.split(":", 2);
        return parts[0].equals("OK") ? new DpdShipment("OK", parts[1], null) : new DpdShipment("ERROR", null, parts[1]);
    }
}
