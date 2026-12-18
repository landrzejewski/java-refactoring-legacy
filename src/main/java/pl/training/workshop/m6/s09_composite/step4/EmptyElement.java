package pl.training.workshop.m6.s09_composite.step4;

import java.util.List;

/**
 * Liść (Leaf): element z atrybutami i bez elementów podrzędnych, zapisywany jako {@code <name .../>}.
 * Niezmienny - atrybuty dostaje w konstruktorze i nie ma metody {@code add}.
 */
record EmptyElement(String name, List<Attribute> attributes) implements Node {
    EmptyElement {
        attributes = List.copyOf(attributes);
    }

    @Override
    public void write(StringBuilder out) {
        out.append('<').append(name);
        attributes.forEach(attribute -> attribute.write(out));
        out.append("/>");
    }

    @Override
    public int count(String elementName) {
        return name.equals(elementName) ? 1 : 0;
    }
}
