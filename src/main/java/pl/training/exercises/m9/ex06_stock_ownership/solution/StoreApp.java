package pl.training.exercises.m9.ex06_stock_ownership.solution;

import java.util.LinkedHashMap;

import pl.training.exercises.m9.ex06_stock_ownership.StoreOperations;
import pl.training.exercises.m9.ex06_stock_ownership.solution.inventory.Inventory;
import pl.training.exercises.m9.ex06_stock_ownership.solution.orders.OrderService;
import pl.training.exercises.m9.ex06_stock_ownership.solution.reports.StockReport;
import pl.training.exercises.m9.ex06_stock_ownership.solution.returns.ReturnService;

/**
 * Rozwiązanie: tabelą {@code stock} zarządza wyłącznie moduł {@code inventory}.
 * Punkt wejścia używany przez testy - nie zmieniaj konstruktora ani sygnatur metod kontraktu.
 */
public class StoreApp implements StoreOperations {
    private final Database db = new Database();
    private final Inventory inventory = new Inventory(db);
    private final OrderService orders = new OrderService(db, inventory);
    private final ReturnService returns = new ReturnService(inventory);
    private final StockReport report = new StockReport(inventory);

    public StoreApp() {
    }

    @Override
    public void addProduct(String sku, String name, int onHand) {
        inventory.register(sku, name, onHand);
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
        return inventory.levelOf(sku).available();
    }

    @Override
    public String stockReport() {
        return report.render();
    }
}
