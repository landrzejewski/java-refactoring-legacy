package pl.training.workshop.m3.s04_clean_architecture.step3.adapter;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.OrderEndpoint;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;
import pl.training.workshop.m3.s04_clean_architecture.step3.core.PlaceOrder;

/** Adapter wejściowy: tłumaczy żądanie HTTP na wywołanie przypadku użycia i wynik na odpowiedź. */
public class OrderController implements OrderEndpoint {
    private final PlaceOrder placeOrder;

    public OrderController(Jdbc jdbc, Smtp smtp) {
        this.placeOrder = new PlaceOrder(jdbc, smtp);
    }

    @Override   // @PostMapping("/orders")
    public String create(Map<String, String> body) {
        long id = placeOrder.place(body.get("email"), new BigDecimal(body.get("amount")));
        return "201 " + id;
    }
}
