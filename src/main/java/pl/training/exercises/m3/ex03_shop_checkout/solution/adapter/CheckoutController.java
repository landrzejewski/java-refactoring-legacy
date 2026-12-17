package pl.training.exercises.m3.ex03_shop_checkout.solution.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex03_shop_checkout.CheckoutEndpoint;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.PlaceOrder;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.PlaceOrderCommand;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.PlacedOrder;

/** Adapter wejściowy: zamienia parametry żądania na komendę i wynik na odpowiedź. Nie zna reguł cenowych. */
public final class CheckoutController implements CheckoutEndpoint {

    private final PlaceOrder placeOrder;

    public CheckoutController(PlaceOrder placeOrder) {
        this.placeOrder = placeOrder;
    }

    @Override
    public String handle(Map<String, String> request) {
        String email = request.get("email");
        if (email == null || !email.contains("@")) {
            return "400 Niepoprawny email";
        }
        String items = request.get("items");
        if (items == null || items.isBlank()) {
            return "400 Pusty koszyk";
        }
        List<PlaceOrderCommand.Item> parsed = new ArrayList<>();
        for (String entry : items.split(",")) {
            String[] parts = entry.split(":");
            String quantityText = parts.length > 1 ? parts[1].trim() : "";
            int quantity = parseQuantity(quantityText);
            if (quantity < 1) {
                return "400 Niepoprawna ilosc: " + quantityText;
            }
            parsed.add(new PlaceOrderCommand.Item(parts[0].trim(), quantity));
        }
        try {
            PlacedOrder placed = placeOrder.place(new PlaceOrderCommand(email, parsed));
            return "201 " + placed.number() + " " + placed.order().total();
        } catch (PlaceOrder.UnknownProductException e) {
            return "404 Brak produktu " + e.sku();
        }
    }

    private static int parseQuantity(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
