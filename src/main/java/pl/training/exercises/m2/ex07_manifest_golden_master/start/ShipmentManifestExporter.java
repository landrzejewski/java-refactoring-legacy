package pl.training.exercises.m2.ex07_manifest_golden_master.start;

import java.time.Instant;
import java.util.List;

import pl.training.exercises.m2.ex07_manifest_golden_master.ManifestExport;
import pl.training.exercises.m2.ex07_manifest_golden_master.Shipment;

/**
 * Start: manifest wysyłek dla przewoźnika. Znacznik czasu z {@code Instant.now()}, wagi formatowane według
 * domyślnych ustawień regionalnych - dwa uruchomienia nigdy nie dają tego samego tekstu.
 */
public class ShipmentManifestExporter implements ManifestExport {

    /** Punkt wejścia używany przez testy i przez stary kod - nie zmieniaj sygnatury. */
    public ShipmentManifestExporter() {
    }

    @Override
    public String export(List<Shipment> shipments) {
        StringBuilder sb = new StringBuilder();
        sb.append("# manifest wysylek\n");
        sb.append("# wygenerowano: ").append(Instant.now()).append("\n");
        sb.append("paczka;przewoznik;waga_kg;miasto\n");
        double sum = 0;
        for (Shipment s : shipments) {
            sb.append(s.parcelId()).append(';').append(s.carrier()).append(';')
                    .append(String.format("%.1f", s.weightKg())).append(';').append(s.city().toUpperCase()).append('\n');
            sum += s.weightKg();
        }
        sb.append("# razem: ").append(shipments.size()).append(" paczek, ").append(String.format("%.1f", sum))
                .append(" kg\n");
        return sb.toString();
    }
}
