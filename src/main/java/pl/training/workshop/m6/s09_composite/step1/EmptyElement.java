package pl.training.workshop.m6.s09_composite.step1;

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
    public String toXml() {
        String xml = "<" + name;
        for (Attribute attribute : attributes) {
            xml += attribute.toXml();
        }
        return xml + "/>";
    }
}
