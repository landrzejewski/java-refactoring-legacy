package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m3.s00_design_cost.Category;

/**
 * Ogólny silnik reguł dla trzech stałych stawek: parsuje konfigurację, ładuje klasy po nazwie, sortuje
 * po priorytecie i wybiera pierwszą pasującą regułę. Złożoność przypadkowa (Brooks, slajd 3.1 KISS).
 */
final class TaxRuleEngine {
    private record Entry(int priority, TaxRule rule) {
    }

    private final List<Entry> entries = new ArrayList<>();

    TaxRuleEngine(String config) {
        for (String item : config.split(";")) {
            String[] parts = item.split(":");
            entries.add(new Entry(Integer.parseInt(parts[1]), load(parts[0])));
        }
        entries.sort(Comparator.comparingInt(Entry::priority));
    }

    BigDecimal rateFor(Category category) {
        for (Entry entry : entries) {
            if (entry.rule().matches(category)) {
                return entry.rule().rate();
            }
        }
        throw new IllegalStateException("no tax rule for " + category);
    }

    private static TaxRule load(String className) {
        try {
            var constructor = Class.forName(className).getDeclaredConstructor();
            return (TaxRule) constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot load tax rule " + className, e);
        }
    }
}
