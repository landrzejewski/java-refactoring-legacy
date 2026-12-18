package pl.training.workshop.m9.s04_layers.step4.orders.api;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s04_layers.step4.orders.application.PlaceOrderUseCase;
import pl.training.workshop.m9.s04_layers.step4.orders.application.PlacedOrder;
import pl.training.workshop.m9.s04_layers.step4.orders.domain.OrderRejected;

/**
 * Nowy kanał: import zamówień z pliku CSV (wiersz: {@code klient,linie}). To już nie refaktoryzacja, tylko
 * funkcja dodana po niej - osobny commit i osobne testy.
 *
 * <p>Kanał zna tylko swój format. Nie powtarza żadnej reguły zamówienia: woła ten sam przypadek użycia co HTTP,
 * więc limit pozycji, ilości i rabat działają tu dokładnie tak samo.
 */
public class CsvOrderImport {
    private final PlaceOrderUseCase placeOrder;

    public CsvOrderImport(PlaceOrderUseCase placeOrder) {
        this.placeOrder = placeOrder;
    }

    public List<String> importCsv(String csv) {
        List<String> results = new ArrayList<>();
        for (String row : csv.split("\\R")) {
            if (row.isBlank()) {
                continue;
            }
            int comma = row.indexOf(',');
            String customer = comma < 0 ? row : row.substring(0, comma);
            String lines = comma < 0 ? "" : row.substring(comma + 1);
            try {
                PlacedOrder order = placeOrder.place(customer, OrderController.parseLines(lines));
                results.add("created " + order.id() + " total=" + order.total());
            } catch (OrderRejected | IllegalArgumentException e) {
                results.add("rejected: " + e.getMessage());
            }
        }
        return results;
    }
}
