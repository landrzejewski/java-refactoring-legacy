package pl.training.exercises.m2.ex07_manifest_golden_master.solution;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import pl.training.exercises.m2.ex07_manifest_golden_master.ManifestExport;
import pl.training.exercises.m2.ex07_manifest_golden_master.Shipment;

/**
 * Rozwiązanie: szwy {@link Clock} i {@link Locale} (Parameterize Constructor). Konstruktor bezargumentowy
 * zostaje i działa jak w start: zegar systemowy, domyślne ustawienia regionalne czytane przy każdym eksporcie.
 * Wynik wzorcowy z maską czasu przechodzi bez zmian, a nowy test sprawdza znacznik czasu bez maski.
 */
public class ShipmentManifestExporter implements ManifestExport {
    private final Clock clock;
    private final Supplier<Locale> locale;

    /** Punkt wejścia używany przez testy i przez stary kod - nie zmieniaj sygnatury. */
    public ShipmentManifestExporter() {
        this(Clock.systemUTC(), () -> Locale.getDefault(Locale.Category.FORMAT));
    }

    /** Szew: stały zegar i jawne ustawienia regionalne. */
    public ShipmentManifestExporter(Clock clock, Locale locale) {
        this(clock, () -> locale);
    }

    private ShipmentManifestExporter(Clock clock, Supplier<Locale> locale) {
        this.clock = clock;
        this.locale = locale;
    }

    @Override
    public String export(List<Shipment> shipments) {
        StringBuilder sb = new StringBuilder();
        sb.append("# manifest wysylek\n");
        sb.append("# wygenerowano: ").append(Instant.now(clock)).append("\n");
        sb.append("paczka;przewoznik;waga_kg;miasto\n");
        double sum = 0;
        for (Shipment s : shipments) {
            sb.append(s.parcelId()).append(';').append(s.carrier()).append(';')
                    .append(kilograms(s.weightKg())).append(';').append(s.city().toUpperCase()).append('\n');
            sum += s.weightKg();
        }
        sb.append("# razem: ").append(shipments.size()).append(" paczek, ").append(kilograms(sum)).append(" kg\n");
        return sb.toString();
    }

    private String kilograms(double weight) {
        return String.format(locale.get(), "%.1f", weight);
    }
}
