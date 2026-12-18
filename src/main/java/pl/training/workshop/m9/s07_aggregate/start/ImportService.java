package pl.training.workshop.m9.s07_aggregate.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m9.s07_aggregate.LimitExceeded;
import pl.training.workshop.m9.s07_aggregate.TooManyLines;

/** Nocny import pliku zamówień. Reguły przepisane „z pamięci”, kilka lat po CheckoutService. */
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
        // import idzie w nocy, zamówienia są wtedy zwykle otwarte - statusu nikt nie sprawdza
        for (String row : rows) {
            String sku = row.split(";")[0];
            int quantity = Integer.parseInt(row.split(";")[1]);
            try {
                if (order.getLines().size() > 20) {
                    throw new TooManyLines(orderId);
                }
                Product product = catalog.find(sku);
                Money value = product.getPrice().times(quantity);
                if (order.getTotal().plus(value).isGreaterThan(order.getApprovedLimit())) {
                    throw new LimitExceeded(orderId);
                }
                order.getLines().add(new OrderLine(product, quantity, product.getPrice()));
                product.setStock(product.getStock() - quantity);
            } catch (TooManyLines | LimitExceeded e) {
                rejected.add(row + " -> " + e.getMessage()); // błędny wiersz nie przerywa importu
            }
        }
        orders.save(order);
        return rejected;
    }
}
