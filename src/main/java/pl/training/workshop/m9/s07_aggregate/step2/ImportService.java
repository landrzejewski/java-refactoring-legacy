package pl.training.workshop.m9.s07_aggregate.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.OrderClosed;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/** Nocny import pliku zamówień. Reguły sprawdza zamówienie - te same co w sklepie. */
class ImportService {
    private final PurchaseOrderRepository orders;
    private final Catalog catalog;

    ImportService(PurchaseOrderRepository orders, Catalog catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    List<String> importFile(String orderId, List<String> rows) {
        List<String> rejected = new ArrayList<>();
        PurchaseOrder order = orders.load(orderId);
        for (String row : rows) {
            String sku = row.split(";")[0];
            int quantity = Integer.parseInt(row.split(";")[1]);
            try {
                Product product = catalog.find(sku);
                order.addLine(new ProductId(sku), quantity, product.getPrice());
                product.setStock(product.getStock() - quantity);
            } catch (OrderClosed | TooManyLines | LimitExceeded e) {
                rejected.add(row + " -> " + e.getMessage()); // błędny wiersz nie przerywa importu
            }
        }
        orders.save(order);
        return rejected;
    }
}
