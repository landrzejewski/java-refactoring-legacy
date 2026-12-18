package pl.training.exercises.m3.ex04_returns_use_case.start.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.exercises.m3.ex04_returns_use_case.CourierHttp;
import pl.training.exercises.m3.ex04_returns_use_case.Jdbc;
import pl.training.exercises.m3.ex04_returns_use_case.ReturnsEndpoint;

/** Servlet zwrotów: parametry HTTP, reguła zwrotu pieniędzy, SQL i zamówienie kuriera w jednej metodzie. */
public class ReturnsServlet implements ReturnsEndpoint {
    private final Jdbc jdbc;
    private final CourierHttp courier;

    public ReturnsServlet(Jdbc jdbc, CourierHttp courier) {
        this.jdbc = jdbc;
        this.courier = courier;
    }

    @Override
    public String doPost(Map<String, String> params) {
        BigDecimal refund = new BigDecimal(params.get("price")).multiply(new BigDecimal(params.get("quantity")));
        if (Boolean.parseBoolean(params.get("opened"))) {
            refund = refund.multiply(new BigDecimal("0.90"));            // opłata za otwarte opakowanie: 10%
        }
        refund = refund.setScale(2, RoundingMode.HALF_UP);
        long id = jdbc.insert("INSERT INTO returns (order_id, refund) VALUES (?, ?)", params.get("order"), refund);
        String pickup = courier.post("/pickups", "address=" + params.get("address") + "&ref=R" + id);
        return "202 R" + id + " refund " + refund + " pickup " + pickup;
    }
}
