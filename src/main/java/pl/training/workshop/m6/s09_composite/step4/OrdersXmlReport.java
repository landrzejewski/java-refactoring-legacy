package pl.training.workshop.m6.s09_composite.step4;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s09_composite.Line;
import pl.training.workshop.m6.s09_composite.Order;
import pl.training.workshop.m6.s09_composite.OrdersReport;

/**
 * Krok 4: operacje na drzewie zamiast operacji na napisie. Raport buduje dokument ({@link #document}),
 * a napis powstaje raz, na końcu, w jednym buforze.
 *
 * <p>Nowa operacja {@link #lineCount} liczy pozycje na drzewie - bez analizowania napisu.
 * Szczegóły zapisu (zamykanie znaczników, cudzysłowy atrybutów) są w jednym miejscu: w klasach węzłów.
 */
public class OrdersXmlReport implements OrdersReport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrdersXmlReport() {
    }

    @Override
    public String render(List<Order> orders) {
        StringBuilder out = new StringBuilder();
        document(orders).write(out);
        return out.toString();
    }

    /** Liczba pozycji {@code <line/>} w dokumencie - operacja na drzewie, nie na napisie. */
    public int lineCount(List<Order> orders) {
        return document(orders).count("line");
    }

    Node document(List<Order> orders) {
        List<Node> children = new ArrayList<>();
        for (Order order : orders) {
            children.add(order(order));
        }
        return new Element("orders", List.of(), children);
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
