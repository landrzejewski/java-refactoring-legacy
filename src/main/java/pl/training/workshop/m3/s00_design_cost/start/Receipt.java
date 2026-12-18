package pl.training.workshop.m3.s00_design_cost.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s00_design_cost.Category;
import pl.training.workshop.m3.s00_design_cost.Line;

/**
 * Paragon. Trzecia kopia reguły VAT: mapy stawek i liter PTU. Litera zależy od stawki, ale zapisano ją
 * osobno dla kategorii - zmiana stawki książek wymaga tu dwóch poprawek.
 */
class Receipt {
    private static final Map<Category, BigDecimal> RATES = Map.of(
            Category.BOOK, new BigDecimal("0.05"),
            Category.FOOD, new BigDecimal("0.08"),
            Category.ELECTRONICS, new BigDecimal("0.23"));
    private static final Map<Category, String> LETTERS = Map.of(
            Category.BOOK, "C",
            Category.FOOD, "B",
            Category.ELECTRONICS, "A");

    List<String> print(List<Line> lines) {
        List<String> out = new ArrayList<>();
        for (Line line : lines) {
            BigDecimal vat = line.net().multiply(RATES.get(line.category())).setScale(2, RoundingMode.HALF_UP);
            BigDecimal gross = line.net().add(vat).setScale(2, RoundingMode.HALF_UP);
            out.add(line.name() + " x" + line.quantity() + " " + gross + " " + LETTERS.get(line.category()));
        }
        return out;
    }
}
