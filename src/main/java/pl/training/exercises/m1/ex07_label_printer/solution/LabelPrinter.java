package pl.training.exercises.m1.ex07_label_printer.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Locale;

import pl.training.exercises.m1.ex07_label_printer.LabelPrinting;
import pl.training.exercises.m1.ex07_label_printer.Parcel;

/**
 * Rozwiązanie: refaktoryzacja lokalna. Każda ukryta reguła ma nazwę i metodę; zachowanie bez zmian.
 */
public class LabelPrinter implements LabelPrinting {
    /** Szerokość pola odbiorcy na etykiecie przewoźnika. */
    static final int MAX_RECIPIENT = 30;
    /** Przewoźnik rozlicza wagę w krokach co 0,5 kg, zawsze w górę. */
    static final BigDecimal WEIGHT_STEPS_PER_KG = new BigDecimal("2");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LabelPrinter() {
    }

    @Override
    public String label(Parcel p) {
        String label = "ODBIORCA: " + recipient(p.recipient()) + "\n"
                + p.street().toUpperCase(Locale.ROOT) + "\n"
                + normalizeZip(p.zip()) + " " + p.city().toUpperCase(Locale.ROOT) + "\n"
                + "WAGA: " + billedWeight(p.weightKg()) + " KG";
        return printable(label);
    }

    /** Reguła 4: nazwa odbiorcy wielkimi literami, ucięta do szerokości pola. */
    static String recipient(String name) {
        String upper = name.toUpperCase(Locale.ROOT);
        return upper.length() > MAX_RECIPIENT ? upper.substring(0, MAX_RECIPIENT) : upper;
    }

    /** Reguła 2: kod pocztowy bez myślnika (5 cyfr) dostaje myślnik; inne zostają bez zmian. */
    static String normalizeZip(String zip) {
        return zip.length() == 5 ? zip.substring(0, 2) + "-" + zip.substring(2) : zip;
    }

    /** Reguła 3: waga zaokrąglona w górę do 0,5 kg, z jednym miejscem po przecinku. */
    static BigDecimal billedWeight(BigDecimal kg) {
        return kg.multiply(WEIGHT_STEPS_PER_KG).setScale(0, RoundingMode.CEILING).divide(WEIGHT_STEPS_PER_KG).setScale(1);
    }

    /**
     * Reguła 1: drukarka termiczna przewoźnika nie drukuje polskich znaków. NFD rozkłada „Ó” na „O” i znak
     * diakrytyczny, ale „Ł” nie ma rozkładu - stąd osobna zamiana.
     */
    static String printable(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("Ł", "L");
    }
}
