package pl.training.exercises.m9.ex06_stock_ownership.start;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m9.ex06_stock_ownership.StoreOperations;
import pl.training.exercises.m9.ex06_stock_ownership.start.orders.OrderService;
import pl.training.exercises.m9.ex06_stock_ownership.start.reports.StockReport;
import pl.training.exercises.m9.ex06_stock_ownership.start.returns.ReturnService;

/**
 * Start: tabela {@code stock} nie ma właściciela - piszą do niej zamówienia, zwroty i panel administratora.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class StoreApp implements StoreOperations {
    private final Database db = new Database();
    private final OrderService orders = new OrderService(db);
    private final ReturnService returns = new ReturnService(db);
    private final StockReport report = new StockReport(db);

    public StoreApp() {
    }

    @Override
    public void addProduct(String sku, String name, int onHand) {
        Map<String, Object> row = new HashMap<>();
        row.put("sku", sku);
        row.put("name", name);
        row.put("on_hand", onHand);
        db.table("stock").put(sku, row);
    }

    @Override
    public String placeOrder(LinkedHashMap<String, Integer> lines) {
        return orders.placeOrder(lines);
    }

    @Override
    public void acceptReturn(String sku, int quantity, boolean damaged) {
        returns.accept(sku, quantity, damaged);
    }

    @Override
    public int onHand(String sku) {
        return (int) db.table("stock").get(sku).get("on_hand");
    }

    @Override
    public String stockReport() {
        return report.render();
    }
}
