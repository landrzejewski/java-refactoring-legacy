package pl.training.workshop.m6.s09_composite.step1;

import java.util.List;

import pl.training.workshop.m6.s09_composite.Line;
import pl.training.workshop.m6.s09_composite.Order;
import pl.training.workshop.m6.s09_composite.OrdersReport;

/**
 * Krok 1: najprostszy węzeł, {@code <line .../>}, buduje liść {@link EmptyElement}.
 *
 * <p>Reszta dokumentu nadal powstaje z napisów. Test porównujący wynik z dotychczasowym napisem
 * (golden master) mówi, czy liść zapisuje się dokładnie tak jak stary fragment.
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
                xml += line(line).toXml();
            }
            xml += "</order>";
        }
        xml += "</orders>";
        return xml;
    }

    private static Node line(Line line) {
        return new EmptyElement("line", List.of(Attribute.of("sku", line.sku()), Attribute.of("qty", line.quantity())));
    }
}
