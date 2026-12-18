package pl.training.exercises.m1.ex07_label_printer;

import java.math.RoundingMode;
import java.util.Locale;

/**
 * Dostarczone „przepisanie” drukarki etykiet: napisane od zera według specyfikacji formatu przewoźnika
 * (cztery linie: odbiorca, ulica, kod i miasto, waga). Krótkie i czytelne - i gubi reguły starego kodu.
 * Nie poprawiaj go: to materiał do testu luki.
 */
public class NaiveLabelPrinter implements LabelPrinting {

    @Override
    public String label(Parcel parcel) {
        return "ODBIORCA: " + parcel.recipient().toUpperCase(Locale.ROOT) + "\n"
                + parcel.street().toUpperCase(Locale.ROOT) + "\n"
                + parcel.zip() + " " + parcel.city().toUpperCase(Locale.ROOT) + "\n"
                + "WAGA: " + parcel.weightKg().setScale(1, RoundingMode.HALF_UP) + " KG";
    }
}
