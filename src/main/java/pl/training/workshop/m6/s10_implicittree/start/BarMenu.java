package pl.training.workshop.m6.s10_implicittree.start;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Start: ukryte drzewo (implicit tree) - struktura hierarchiczna zapisana w konwencji danych.
 *
 * <p>Zestaw combo to lista, której pierwszy element jest nazwą, a kolejne to napisy
 * {@code "nazwa=cena"} albo zagnieżdżone listy (podzestawy). Znaczenie elementu wynika
 * z jego pozycji i typu w czasie działania, a nie z typu w kodzie.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>{@link #price} i {@link #render} osobno powtarzają tę samą analizę: {@code instanceof},
 *       rzutowanie, szukanie znaku {@code '='}, ten sam wyjątek dla nieznanego elementu;</li>
 *   <li>nowa operacja (np. liczba produktów w zestawie) to trzecia kopia tej analizy;</li>
 *   <li>kompilator nie pomoże: {@code List<?>} przyjmie wszystko, błąd wyjdzie w działaniu;</li>
 *   <li>{@code render} dla każdego zestawu woła {@code price}, które znów przechodzi całe
 *       poddrzewo - przy głębokim zagnieżdżeniu koszt rośnie z kwadratem głębokości.</li>
 * </ul>
 * Komunikaty błędów („combo needs a name”, „product needs a price: ...”, „unsupported element: ...”)
 * są obserwowalnym zachowaniem i muszą zostać.
 */
public final class BarMenu {
    public Money price(List<?> combo) {
        requireName(combo);
        Money total = Money.ZERO;
        for (Object element : combo.subList(1, combo.size())) {
            if (element instanceof String product) {
                total = total.plus(productPrice(product));
            } else if (element instanceof List<?> nested) {
                total = total.plus(price(nested));
            } else {
                throw new IllegalArgumentException("unsupported element: " + element);
            }
        }
        return total;
    }

    public String render(List<?> combo) {
        StringBuilder text = new StringBuilder();
        render(combo, 0, text);
        return text.toString();
    }

    private void render(List<?> combo, int depth, StringBuilder text) {
        // Pułapka: get(0) przed walidacją - dla pustej listy render rzuci wyjątek indeksu,
        // a nie "combo needs a name" (price wywołane wcześniej ukrywa to w teście).
        text.append("  ".repeat(depth)).append(combo.get(0))
                .append(' ').append(price(combo)).append('\n');
        for (Object element : combo.subList(1, combo.size())) {
            if (element instanceof String product) {
                // Druga kopia analizy napisu "nazwa=cena" (pierwsza jest w productPrice).
                text.append("  ".repeat(depth + 1)).append(product, 0, product.indexOf('='))
                        .append(' ').append(productPrice(product)).append('\n');
            } else if (element instanceof List<?> nested) {
                render(nested, depth + 1, text);
            } else {
                throw new IllegalArgumentException("unsupported element: " + element);
            }
        }
    }

    private static void requireName(List<?> combo) {
        if (combo.isEmpty() || !(combo.getFirst() instanceof String)) {
            throw new IllegalArgumentException("combo needs a name");
        }
    }

    private static Money productPrice(String product) {
        if (!product.contains("=")) {
            throw new IllegalArgumentException("product needs a price: " + product);
        }
        return Money.of(product.substring(product.indexOf('=') + 1));
    }
}
