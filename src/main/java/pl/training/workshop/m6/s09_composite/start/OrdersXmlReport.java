package pl.training.workshop.m6.s09_composite.start;

import java.util.List;

import pl.training.workshop.m6.s09_composite.Line;
import pl.training.workshop.m6.s09_composite.Order;
import pl.training.workshop.m6.s09_composite.OrdersReport;

/**
 * Start: drzewo dokumentu ukryte w napisie (implicit tree, slajd 6.9).
 *
 * <p>Kod sam pilnuje otwierania i zamykania znaczników oraz cudzysłowów atrybutów. Znaków specjalnych
 * nie zamienia na encje: SKU {@code A&B} trafia do pliku dosłownie. Żeby policzyć pozycje w dokumencie,
 * trzeba by ponownie analizować napis.
 */
public class OrdersXmlReport implements OrdersReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrdersXmlReport() {
    }

    @Override
    public String render(List<Order> orders) {
        String xml = "<orders>";
        for (Order order : orders) {
            xml += "<order id='" + order.id() + "'>";
            for (Line line : order.lines()) {
                xml += "<line sku='" + line.sku() + "' qty='" + line.quantity() + "'/>";
            }
            xml += "</order>";
        }
        xml += "</orders>";
        return xml;
    }
}
