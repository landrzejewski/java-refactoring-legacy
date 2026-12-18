package pl.training.workshop.m6.s09_composite.step3;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s09_composite.Line;
import pl.training.workshop.m6.s09_composite.Order;
import pl.training.workshop.m6.s09_composite.OrdersReport;

/**
 * Krok 3: korzeń {@code <orders>} też jest kompozytem. Cały dokument to drzewo, a raport już tylko je buduje.
 *
 * <p>Węzły nadal zwracają napisy, które rodzic skleja - zapis do jednego bufora to krok 4.
 */
public class OrdersXmlReport implements OrdersReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrdersXmlReport() {
    }

    @Override
    public String render(List<Order> orders) {
        List<Node> children = new ArrayList<>();
        for (Order order : orders) {
            children.add(order(order));
        }
        return new Element("orders", List.of(), children).toXml();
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
