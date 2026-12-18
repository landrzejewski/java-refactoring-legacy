package pl.training.workshop.m9.s07_aggregate.step4;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.OrderClosed;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/** Nocny import pliku zamówień. Reguły sprawdza zamówienie - te same co w sklepie. */
class ImportService {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;
    private final Inventory inventory;

    ImportService(PurchaseOrderRepository orders, Catalog catalog, Inventory inventory) {
        this.orders = orders;
        this.catalog = catalog;
        this.inventory = inventory;
    }

    List<String> importFile(String orderId, List<String> rows) {
        List<String> rejected = new ArrayList<>();
        List<OrderLine> accepted = new ArrayList<>();
        OptimisticRetry.run(() -> {
            rejected.clear(); // każda próba od nowa, na aktualnej wersji zamówienia
            accepted.clear();
            PurchaseOrder order = orders.load(orderId);
            for (String row : rows) {
                String sku = row.split(";")[0];
                int quantity = Integer.parseInt(row.split(";")[1]);
                try {
                    Money price = catalog.find(sku).getPrice();
                    order.addLine(new ProductId(sku), quantity, price);
                    accepted.add(new OrderLine(new ProductId(sku), quantity, price));
                } catch (OrderClosed | TooManyLines | LimitExceeded e) {
                    rejected.add(row + " -> " + e.getMessage()); // błędny wiersz nie przerywa importu
                }
            }
            orders.save(order);
        });
        accepted.forEach(line -> inventory.reserve(line.productId(), line.quantity())); // poza pętlą ponowień
        return rejected;
    }
}
