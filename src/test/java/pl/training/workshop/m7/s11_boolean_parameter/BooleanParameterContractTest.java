package pl.training.workshop.m7.s11_boolean_parameter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Usunięcie flag z eksportu raportu (slajd 7.11). Wynik ma być bajtowo identyczny dla każdej z czterech dawnych
 * kombinacji flag. Hooki opisują tylko okres przejściowy: kiedy stara metoda jest przestarzała, a kiedy znika.
 */
abstract class BooleanParameterContractTest {
    static final List<SalesRow> ROWS = List.of(
            new SalesRow("BOOK-1", 3, new BigDecimal("267.00")),
            new SalesRow("CABLE-1", 11, new BigDecimal("207.96")));
    static final String HEADER = "sku;quantity;revenue\n";
    static final String BODY = "BOOK-1;3;267.00\nCABLE-1;11;207.96\n";

    /**
     * Hook wariantu: eksport opisany dawnymi flagami. Domyślnie woła starą metodę {@code export(List, boolean, boolean)}
     * przez refleksję na {@link #exporterType()} - tak {@code StartTest} kompiluje się także po
     * {@code warsztat.sh jump} do kroku 3, w którym tej metody już nie ma (wtedy test pada, bo kontrakt się zmienił).
     * {@code Step3Test} nadpisuje hook i tłumaczy flagi na nowe metody według tabeli:
     * compressed → exportCompressed/exportPlain, includeHeader → Header.
     */
    protected byte[] exportWithFlags(List<SalesRow> rows, boolean compressed, boolean includeHeader) {
        try {
            Object exporter = exporterType().getConstructor().newInstance();
            Method export = exporterType().getMethod("export", List.class, boolean.class, boolean.class);
            return (byte[]) export.invoke(exporter, rows, compressed, includeHeader);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("brak starej metody export(List, boolean, boolean) w " + exporterType().getName(), e);
        }
    }

    /** Hook wariantu: trzy miejsca wywołań w kodzie produkcyjnym, pod nazwami archive, admin i accounting. */
    protected abstract Map<String, Function<List<SalesRow>, byte[]>> clients();

    /** Hook wariantu: zapis do newslettera. */
    protected abstract void subscribe(SubscriberStore store, String email, boolean marketingConsent);

    protected abstract Class<?> exporterType();

    protected abstract Class<?> newsletterType();

    /** Stan starej metody z flagami w tym kroku. */
    protected FlagMethod flagMethod() {
        return FlagMethod.PRESENT;
    }

    static byte[] plain(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    static byte[] gzip(String text) {
        var out = new ByteArrayOutputStream();
        try (var zip = new GZIPOutputStream(out)) {
            zip.write(plain(text));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    /** Łapie każdą pomyłkę w tłumaczeniu flag, np. {@code export(d, true, false)} → {@code exportCompressed(d, INCLUDED)}. */
    @ParameterizedTest(name = "compressed={0}, includeHeader={1}")
    @CsvSource({"true, true", "true, false", "false, true", "false, false"})
    @DisplayName("każda z czterech dawnych kombinacji flag daje bajtowo ten sam wynik")
    void everyFlagCombinationKeepsBytes(boolean compressed, boolean includeHeader) {
        String text = (includeHeader ? HEADER : "") + BODY;
        byte[] expected = compressed ? gzip(text) : plain(text);
        assertArrayEquals(expected, exportWithFlags(ROWS, compressed, includeHeader));
    }

    @Nested
    @DisplayName("miejsca wywołań")
    class Clients {
        /** Łapie zamianę argumentów przy przełączaniu klienta: archiwum dostałoby nagłówek. */
        @Test
        @DisplayName("archiwum nocne: skompresowane, bez nagłówka")
        void archiveIsCompressedWithoutHeader() {
            assertArrayEquals(gzip(BODY), clients().get("archive").apply(ROWS));
        }

        @Test
        @DisplayName("panel administratora: zwykły CSV z nagłówkiem")
        void adminDownloadIsPlainWithHeader() {
            assertArrayEquals(plain(HEADER + BODY), clients().get("admin").apply(ROWS));
        }

        @Test
        @DisplayName("biuro rachunkowe: skompresowane, z nagłówkiem")
        void accountingFeedIsCompressedWithHeader() {
            assertArrayEquals(gzip(HEADER + BODY), clients().get("accounting").apply(ROWS));
        }
    }

    @Nested
    @DisplayName("zgoda marketingowa to dana, nie flaga sterująca")
    class MarketingConsent {
        /** Łapie „usunięcie flagi” także tutaj: subscribeWithConsent/subscribeWithoutConsent albo enum w sygnaturze. */
        @Test
        @DisplayName("subscribe(String, boolean) zostaje we wszystkich wariantach")
        void consentStaysBoolean() throws NoSuchMethodException {
            newsletterType().getMethod("subscribe", String.class, boolean.class);
        }

        @Test
        @DisplayName("zgoda jest zapisywana dokładnie tak, jak przyszła z formularza")
        void consentIsStoredAsGiven() {
            List<String> saved = new ArrayList<>();
            SubscriberStore store = (email, consent) -> saved.add(email + " " + consent);
            subscribe(store, " Anna@Example.com ", true);
            subscribe(store, "bartek@example.com", false);
            assertEquals(List.of("anna@example.com true", "bartek@example.com false"), saved);
        }
    }

    @Nested
    @DisplayName("okres przejściowy starej metody")
    class TransitionPeriod {
        @Test
        @DisplayName("export(List, boolean, boolean): obecna, przestarzała z forRemoval albo usunięta - zależnie od kroku")
        void flagMethodFollowsTransition() {
            Optional<Method> export = Arrays.stream(exporterType().getMethods())
                    .filter(m -> m.getName().equals("export"))
                    .filter(m -> Arrays.equals(m.getParameterTypes(), new Class<?>[]{List.class, boolean.class, boolean.class}))
                    .findFirst();
            switch (flagMethod()) {
                case PRESENT -> {
                    assertTrue(export.isPresent());
                    assertFalse(export.get().isAnnotationPresent(Deprecated.class));
                }
                case DEPRECATED -> {
                    assertTrue(export.isPresent());
                    assertTrue(export.get().getAnnotation(Deprecated.class).forRemoval(),
                            "przestarzała metoda ma zapowiedziane usunięcie");
                }
                case REMOVED -> assertTrue(export.isEmpty(), "po Safe Delete metoda z flagami nie istnieje");
            }
        }
    }
}
