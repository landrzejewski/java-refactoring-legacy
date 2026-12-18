package pl.training.workshop.m3.s00_design_cost.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m3.s00_design_cost.Category;
import pl.training.workshop.m3.s00_design_cost.Line;

/**
 * Projekt C (step2): ten sam właściciel reguły VAT, ale stawki wylicza „silnik reguł” ładowany refleksją
 * z konfiguracji. Zasada otwarte-zamknięte zastosowana tam, gdzie jej przyczyny nie ma: trzy stałe stawki nie
 * potrzebują wtyczek, priorytetów ani ładowania klas po nazwie. To nie jest „lepszy krok” - to przerost.
 */
final class TaxPolicy {
    private static final BigDecimal EIGHT = new BigDecimal("0.08");
    private static final BigDecimal TWENTY_THREE = new BigDecimal("0.23");

    private final TaxRuleEngine engine = new TaxRuleEngine(TaxRulesConfig.RULES);

    BigDecimal rate(Category category) {
        return engine.rateFor(category);
    }

    /** VAT pozycji zaokrąglony do grosza - od każdej pozycji osobno. */
    BigDecimal vat(Line line) {
        return line.net().multiply(rate(line.category())).setScale(2, RoundingMode.HALF_UP);
    }

    BigDecimal gross(Line line) {
        return line.net().add(vat(line)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Litera PTU wynika ze stawki (tabela z ustawy), a nie z kategorii. */
    String ptuLetter(Category category) {
        BigDecimal rate = rate(category);
        if (rate.equals(TWENTY_THREE)) {
            return "A";
        }
        if (rate.equals(EIGHT)) {
            return "B";
        }
        return "C";
    }
}
