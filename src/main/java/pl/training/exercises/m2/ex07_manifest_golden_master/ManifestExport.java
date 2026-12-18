package pl.training.exercises.m2.ex07_manifest_golden_master;

import java.util.List;

/** Kontrakt ćwiczenia: eksport manifestu wysyłek dla przewoźnika (plik CSV). Nie zmieniaj. */
public interface ManifestExport {
    String export(List<Shipment> shipments);
}
