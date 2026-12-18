package pl.training.workshop.m6.s09_composite.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s09_composite.Line;
import pl.training.workshop.m6.s09_composite.Order;
import pl.training.workshop.m6.s09_composite.OrdersReport;

/**
 * Krok 2: zamówienie buduje kompozyt {@link Element} z liśćmi pozycji.
 *
 * <p>Ręczne domykanie {@code </order>} zniknęło - pilnuje go kompozyt. Korzeń {@code <orders>} nadal jest
 * sklejany z napisów.
 */
public class OrdersXmlReport implements OrdersReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrdersXmlReport() {
    }

    @Override
    public String render(List<Order> orders) {
        String xml = "<orders>";
        for (Order order : orders) {
            xml += order(order).toXml();
        }
        xml += "</orders>";
        return xml;
    }

    private static Node order(Order order) {
        List<Node> lines = new ArrayList<>();
        for (Line line : order.lines()) {
            lines.add(line(line));
        }
        return new Element("order", List.of(Attribute.of("id", order.id())), lines);
    }

    private static Node line(Line line) {
        return new EmptyElement("line", List.of(Attribute.of("sku", line.sku()), Attribute.of("qty", line.quantity())));
    }
}
