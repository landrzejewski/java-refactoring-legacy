package pl.training.exercises.m1.ex07_label_printer.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Locale;

import pl.training.exercises.m1.ex07_label_printer.LabelPrinting;
import pl.training.exercises.m1.ex07_label_printer.Parcel;

/**
 * Stara drukarka etykiet przewoźnika (2016). Tu pracujesz; nie zmieniaj tylko konstruktora.
 */
public class LabelPrinter implements LabelPrinting {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LabelPrinter() {
    }

    @Override
    public String label(Parcel p) {
        String name = p.recipient().toUpperCase(Locale.ROOT);
        if (name.length() > 30) {
            name = name.substring(0, 30);
        }
        String s = "ODBIORCA: " + name + "\n";
        s += p.street().toUpperCase(Locale.ROOT) + "\n";
        String zip = p.zip();
        if (zip.length() == 5) {
            zip = zip.substring(0, 2) + "-" + zip.substring(2);
        }
        s += zip + " " + p.city().toUpperCase(Locale.ROOT) + "\n";
        BigDecimal two = new BigDecimal("2");
        BigDecimal w = p.weightKg().multiply(two).setScale(0, RoundingMode.CEILING).divide(two).setScale(1);
        s += "WAGA: " + w + " KG";
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace("Ł", "L");
        return s;
    }
}
