package pl.training.exercises.m6.ex12_product_import;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zachowanie obu importerów zapisane przed Form Template Method. Wspólne dla start (Twój kod) i solution.
 * Najważniejsza pułapka: kopie różnią się regułą ceny 0 (CSV odrzuca, JSON przyjmuje).
 */
abstract class ProductImportContractTest {
    private final EventLog log = new EventLog();
    private final ProductStore store = (sku, name, price) -> log.record("upsert " + sku + " " + name + " " + price);

    protected abstract ProductImport newCsvImporter(ProductStore store);

    protected abstract ProductImport newJsonImporter(ProductStore store);

    private String csv(String content) {
        return newCsvImporter(store).importFrom(content);
    }

    private String json(String content) {
        return newJsonImporter(store).importFrom(content);
    }

    private static String record(String sku, String name, String price) {
        return "{\"sku\":\"" + sku + "\",\"name\":\"" + name + "\",\"price\":\"" + price + "\"}";
    }

    @Nested
    @DisplayName("CSV")
    class Csv {
        @Test
        @DisplayName("poprawne wiersze trafiają do katalogu w kolejności pliku, pola są przycinane")
        void importsValidRowsInOrder() {
            String summary = csv("sku;name;price\nBOOK-1; Refaktoryzacja ;89.00\nMUG-1;Kubek;24.50\n");
            assertEquals("imported 2, rejected 0", summary);
            assertEquals(List.of("upsert BOOK-1 Refaktoryzacja 89.00", "upsert MUG-1 Kubek 24.50"), log.events());
        }

        /** Łapie: wspólne {@code records()} bez pomijania nagłówka - nagłówek liczony jako odrzucony. */
        @Test
        @DisplayName("nagłówek i puste linie nie są liczone")
        void headerAndBlankLinesAreIgnored() {
            assertEquals("imported 1, rejected 0", csv("sku;name;price\n\nCABLE-1;Kabel USB;19.90\n   \n"));
        }

        @Test
        @DisplayName("zła liczba kolumn, nieliczbowa cena, pusty SKU i cena ujemna są odrzucane bez zapisu")
        void invalidRowsAreRejected() {
            String summary = csv("sku;name;price\nA;B\nMUG-1;Kubek;abc\n ;Bez SKU;5.00\nPHONE-1;Telefon;-1.00\n");
            assertEquals("imported 0, rejected 4", summary);
            assertEquals(List.of(), log.events());
        }

        /** Łapie: wspólna walidacja wzięta z JSON ({@code signum() < 0}). */
        @Test
        @DisplayName("cena 0 jest odrzucana")
        void zeroPriceIsRejected() {
            assertEquals("imported 0, rejected 1", csv("sku;name;price\nGIFT-1;Gratis;0.00\n"));
        }

        @Test
        @DisplayName("pusty plik i sam nagłówek dają zero zaimportowanych")
        void emptyFile() {
            assertEquals("imported 0, rejected 0", csv(""));
            assertEquals("imported 0, rejected 0", csv("sku;name;price"));
        }
    }

    @Nested
    @DisplayName("JSON Lines")
    class Json {
        @Test
        @DisplayName("poprawne rekordy trafiają do katalogu w kolejności pliku")
        void importsValidRecordsInOrder() {
            String summary = json(record("BOOK-1", "Refaktoryzacja", "89.00") + "\n" + record("MUG-1", "Kubek", "24.50"));
            assertEquals("imported 2, rejected 0", summary);
            assertEquals(List.of("upsert BOOK-1 Refaktoryzacja 89.00", "upsert MUG-1 Kubek 24.50"), log.events());
        }

        /** Łapie: wspólne {@code records()} pomijające pierwszą linię „jak w CSV” - pierwszy produkt by zniknął. */
        @Test
        @DisplayName("pierwsza linia to już dane, nie nagłówek")
        void firstLineIsData() {
            assertEquals("imported 1, rejected 0", json(record("CABLE-1", "Kabel USB", "19.90")));
        }

        @Test
        @DisplayName("niepoprawny rekord, nieliczbowa cena, pusty SKU i cena ujemna są odrzucane")
        void invalidRecordsAreRejected() {
            String content = String.join("\n", "{\"sku\":\"X\"}", record("MUG-1", "Kubek", "abc"),
                    record(" ", "Bez SKU", "5.00"), record("PHONE-1", "Telefon", "-1.00"));
            assertEquals("imported 0, rejected 4", json(content));
            assertEquals(List.of(), log.events());
        }

        /** Łapie: wspólna walidacja wzięta z CSV ({@code signum() <= 0}) - gratisy z marketplace'u by zniknęły. */
        @Test
        @DisplayName("cena 0 jest PRZYJMOWANA (różnica o niejasnym statusie - zostaje)")
        void zeroPriceIsAccepted() {
            assertEquals("imported 1, rejected 0", json(record("GIFT-1", "Gratis", "0.00")));
            assertEquals(List.of("upsert GIFT-1 Gratis 0.00"), log.events());
        }

        /** Łapie: przycinanie pól przeniesione z CSV do wspólnego kroku. */
        @Test
        @DisplayName("nazwa nie jest przycinana")
        void nameIsNotTrimmed() {
            json(record("MUG-1", " Kubek ", "24.50"));
            assertEquals(List.of("upsert MUG-1  Kubek  24.50"), log.events());
        }
    }

    @Test
    @DisplayName("ten sam SKU dwa razy w pliku: dwa zapisy, ostatni wygrywa w katalogu")
    void duplicateSkuIsUpsertedTwice() {
        csv("sku;name;price\nMUG-1;Kubek;24.50\nMUG-1;Kubek duży;29.00\n");
        assertEquals(List.of("upsert MUG-1 Kubek 24.50", "upsert MUG-1 Kubek duży 29.00"), log.events());
    }
}
