package pl.training.workshop.m6.s04_builder.step1;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Węzeł drzewa XML (Kompozyt). Atrybuty w kolejności dodania, wartości z zamianą znaków specjalnych.
 * Węzeł bez dzieci zapisuje się jako znacznik pusty, np. {@code <parcels/>}.
 */
public class TagNode {
    private final String name;
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<TagNode> children = new ArrayList<>();

    public TagNode(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public void addAttribute(String attribute, String value) {
        attributes.put(attribute, value);
    }

    public void add(TagNode child) {
        children.add(child);
    }

    public String toXml() {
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
