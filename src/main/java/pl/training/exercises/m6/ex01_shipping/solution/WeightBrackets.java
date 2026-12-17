package pl.training.exercises.m6.ex01_shipping.solution;

import java.math.BigDecimal;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Cennik progowy: stała cena w każdym przedziale wagi, górna granica przedziału włącznie. */
record WeightBrackets(NavigableMap<Integer, BigDecimal> priceUpTo, BigDecimal heavier) implements Tariff {

    static WeightBrackets of(Map<Integer, String> priceUpTo, String heavier) {
        NavigableMap<Integer, BigDecimal> brackets = new TreeMap<>();
        priceUpTo.forEach((grams, price) -> brackets.put(grams, new BigDecimal(price)));
        return new WeightBrackets(brackets, new BigDecimal(heavier));
    }

    @Override
    public BigDecimal priceFor(int grams) {
        Map.Entry<Integer, BigDecimal> bracket = priceUpTo.ceilingEntry(grams);
        return bracket != null ? bracket.getValue() : heavier;
    }
}
