package pl.training.workshop.m6.s04_builder.step4;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Węzeł drzewa XML (Kompozyt). Krok 4: klasa i konstruktor widoczne tylko w pakiecie, bo węzły tworzy już
 * wyłącznie budowniczy (slajd 6.4, mechanika, punkt 4).
 *
 * <p>Atrybuty w kolejności dodania, wartości z zamianą znaków specjalnych.
 * Węzeł bez dzieci zapisuje się jako znacznik pusty, np. {@code <parcels/>}.
 */
class TagNode {
    private final String name;
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<TagNode> children = new ArrayList<>();

    TagNode(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }

    void addAttribute(String attribute, String value) {
        attributes.put(attribute, value);
    }

    void add(TagNode child) {
        children.add(child);
    }

    String toXml() {
        StringBuilder xml = new StringBuilder("<").append(name);
        attributes.forEach((attribute, value) -> xml.append(' ').append(attribute).append("=\"").append(escape(value)).append('"'));
        if (children.isEmpty()) {
            return xml.append("/>").toString();
        }
        xml.append('>');
        children.forEach(child -> xml.append(child.toXml()));
        return xml.append("</").append(name).append('>').toString();
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
