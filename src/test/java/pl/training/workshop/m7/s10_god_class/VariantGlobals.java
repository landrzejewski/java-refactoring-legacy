package pl.training.workshop.m7.s10_god_class;

import java.lang.reflect.Field;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Dostęp do statycznego stanu wariantu: bazy, poczty, bramki i zegara z pakietu, w którym leży dany
 * {@code ShopManager}. Każdy wariant ma własne kopie tych klas, więc testy różnych kroków nie dzielą stanu.
 *
 * <p>Przez refleksję, bo klasy są w każdym pakiecie inne, a test kontraktu ma być jeden. W kodzie projektu
 * zrobilibyśmy to zwykłymi wywołaniami - tu to cena za trzymanie wszystkich kroków obok siebie.
 */
final class VariantGlobals {
    private final String pkg;

    VariantGlobals(Shop shop) {
        this.pkg = shop.getClass().getPackageName();
    }

    void reset() {
        invokeStatic("LegacyDb", "reset");
        invokeStatic("LegacyMailer", "reset");
        invokeStatic("LegacyPaymentGateway", "reset");
    }

    void clock(Clock clock) {
        try {
            type("ShopManager").getField("clock").set(null, clock);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    List<String> mail() {
        return strings("LegacyMailer", "SENT");
    }

    List<String> gateway() {
        return strings("LegacyPaymentGateway", "LOG");
    }

    List<String> audit() {
        return strings("LegacyDb", "AUDIT");
    }

    /** Wiersze tabeli jako tekst; tabele PRODUCTS i INVOICES we wszystkich krokach są {@code Object[]}. */
    List<String> rows(String table) {
        Map<?, ?> rows = (Map<?, ?>) staticField("LegacyDb", table);
        return rows.values().stream().map(row -> Arrays.toString((Object[]) row)).toList();
    }

    private List<String> strings(String type, String field) {
        return ((List<?>) staticField(type, field)).stream().map(String::valueOf).toList();
    }

    private Object staticField(String type, String name) {
        try {
            Field field = type(type).getField(name);
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private void invokeStatic(String type, String method) {
        try {
            type(type).getMethod(method).invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private Class<?> type(String simpleName) throws ClassNotFoundException {
        return Class.forName(pkg + "." + simpleName);
    }
}
