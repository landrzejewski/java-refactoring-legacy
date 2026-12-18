package pl.training.workshop.m6.s09_composite.step4;

import java.util.List;

/**
 * Kompozyt (Composite): element z atrybutami i elementami podrzędnymi. Swoją część wyniku tworzy,
 * wywołując tę samą operację na każdym dziecku.
 *
 * <p>Element bez dzieci zapisuje się jako para znaczników {@code <order id='X'></order>}, a nie jako
 * {@code <order id='X'/>} - tak robił stary kod, a odbiorca pliku może na tym polegać.
 *
 * <p>Wariant bezpieczny i niezmienny: dzieci przychodzą w konstruktorze, nie ma {@code add}, więc drzewo
 * powstaje od liści do korzenia i nie da się zrobić cyklu (węzeł nie może być własnym potomkiem).
 */
record Element(String name, List<Attribute> attributes, List<Node> children) implements Node {
    Element {
        attributes = List.copyOf(attributes);
        children = List.copyOf(children);
    }

    @Override
    public void write(StringBuilder out) {
        out.append('<').append(name);
        attributes.forEach(attribute -> attribute.write(out));
        out.append('>');
        children.forEach(child -> child.write(out)); // rekurencja po drzewie
        out.append("</").append(name).append('>');
    }

    @Override
    public int count(String elementName) {
        int own = name.equals(elementName) ? 1 : 0;
        return own + children.stream().mapToInt(child -> child.count(elementName)).sum();
    }
}
