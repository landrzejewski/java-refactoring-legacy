package pl.training.exercises.m2.ex07_manifest_golden_master;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Wynik wzorcowy manifestu: najpierw z maską znacznika czasu i ustalonym {@code Locale.GERMANY} (działa na
 * start bez zmiany kodu), potem - gdy kod ma szew zegara - bez maski.
 */
abstract class ManifestContractTest {
    static final List<Shipment> SHIPMENTS = List.of(
            new Shipment("P-1001", "COURIER", 2.5, "Poznań"),
            new Shipment("P-1002", "EXPRESS", 12.25, "Kraków"),
            new Shipment("P-1003", "COURIER", 0.35, "Łódź"),
            new Shipment("P-1004", "PICKUP_POINT", 7.0, "Gdańsk"));
    static final Instant NOW = Instant.parse("2026-03-02T07:30:00Z");
    static final Path APPROVED = Path.of("src", "test", "resources", "approved", "m2-ex07-shipment-manifest.txt");

    private Locale originalLocale;

    protected abstract ManifestExport newExporter();

    /** Hook: czy wariant ma szew zegara i ustawień regionalnych. */
    protected boolean hasSeams() {
        return false;
    }

    protected ManifestExport newExporter(Clock clock, Locale locale) {
        throw new UnsupportedOperationException("start nie ma szwu");
    }

    static String maskTimestamp(String manifest) {
        return manifest.replaceAll("(?m)^# wygenerowano: .*$", "# wygenerowano: <czas>");
    }

    @BeforeEach
    void fixLocale() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    @Test
    @DisplayName("wynik wzorcowy z maską znacznika czasu i Locale.GERMANY")
    void goldenMasterMasked() {
        Approvals.verify("m2-ex07-shipment-manifest.txt", maskTimestamp(newExporter().export(SHIPMENTS)));
    }

    @Test
    @DisplayName("pusty manifest: nagłówki i 0 paczek")
    void emptyManifest() {
        assertEquals("""
                # manifest wysylek
                # wygenerowano: <czas>
                paczka;przewoznik;waga_kg;miasto
                # razem: 0 paczek, 0,0 kg
                """, maskTimestamp(newExporter().export(List.of())));
    }

    @Test
    @DisplayName("po szwie: cały manifest ze stałego zegara, bez maski, względem tego samego pliku wzorcowego")
    void timestampFromFixedClock() throws IOException {
        assumeTrue(hasSeams(), "start nie ma szwu zegara - znacznik czasu tylko maskowany");
        String manifest = newExporter(Clock.fixed(NOW, ZoneOffset.UTC), Locale.GERMANY).export(SHIPMENTS);
        String approved = Files.readString(APPROVED, StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals(approved.replace("<czas>", "2026-03-02T07:30:00Z"), manifest);
        assertEquals("# wygenerowano: 2026-03-02T07:30:00Z", manifest.lines().toList().get(1));
    }

    @Test
    @DisplayName("po szwie: jawne Locale.US daje kropkę dziesiętną mimo domyślnego GERMANY")
    void explicitLocale() {
        assumeTrue(hasSeams(), "start nie ma szwu ustawień regionalnych");
        String manifest = newExporter(Clock.fixed(NOW, ZoneOffset.UTC), Locale.US).export(SHIPMENTS);
        assertEquals("P-1001;COURIER;2.5;POZNAŃ", manifest.lines().toList().get(3));
    }
}
