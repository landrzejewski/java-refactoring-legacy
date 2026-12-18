package pl.training.workshop.m3.s04_clean_architecture.step4.adapter;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s04_clean_architecture.OrderEndpoint;
import pl.training.workshop.m3.s04_clean_architecture.step4.core.PlaceOrder;

/** Adapter wejściowy: dostaje przypadek użycia z korzenia kompozycji, sam niczego nie tworzy. */
public class OrderController implements OrderEndpoint {
    private final PlaceOrder placeOrder;

    public OrderController(PlaceOrder placeOrder) {
        this.placeOrder = placeOrder;
    }

    @Override   // @PostMapping("/orders")
    public String create(Map<String, String> body) {
        long id = placeOrder.place(body.get("email"), new BigDecimal(body.get("amount")));
        return "201 " + id;
    }
}
