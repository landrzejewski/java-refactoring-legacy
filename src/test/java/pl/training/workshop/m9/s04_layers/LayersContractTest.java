package pl.training.workshop.m9.s04_layers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt sceny m9/s04: odpowiedzi kanału HTTP i zapisane zamówienia są identyczne w każdym wariancie,
 * niezależnie od tego, w której warstwie leżą reguły. Test architektury czyta podpakiety modułu
 * {@code orders} jako warstwy (slajd 9.4: dziedzina nie zależy od infrastruktury ani API, aplikacja nie zależy od API).
 */
abstract class LayersContractTest {
    /** Dozwolone kierunki zależności między warstwami modułu zamówień. */
    static final Map<String, Set<String>> ALLOWED_LAYERS = Map.of(
            "api", Set.of("application", "domain"),
            "application", Set.of("domain"),
            "infrastructure", Set.of("application", "domain"),
            "domain", Set.of());

    /** Hook: nowa aplikacja w danym wariancie (zawsze przez {@code new OrderApp()}). */
    protected abstract OrderApi newApp();

    /** Hook: pakiet wariantu, np. {@code "pl.training.workshop.m9.s04_layers.step2"}. */
    protected abstract String variantPackage();

    /** Hook: stan bazowy zapadki - naruszenia kierunku zależności między warstwami w wariancie. */
    protected Set<String> knownViolations() {
        return Set.of();
    }

    static Map<String, String> form(String customer, String lines) {
        return Map.of("customer", customer, "lines", lines);
    }

    static String lines(int count, String line) {
        return IntStream.range(0, count).mapToObj(i -> line).collect(Collectors.joining(";"));
    }

    @Nested
    @DisplayName("kanał HTTP")
    class HttpChannel {
        @Test
        @DisplayName("poprawne zamówienie: 201, numer, wartość i zapis")
        void validOrderIsCreatedAndStored() {
            OrderApi app = newApp();

            HttpResponse response = app.post(form("C1", "P1:2:19.99;P2:1:5.00"));

            assertEquals(new HttpResponse(201, "created ZAM-1 total=44.98"), response);
            assertEquals(List.of("ZAM-1;C1;44.98"), app.storedOrders());
        }

        @Test
        @DisplayName("rabat 5% już od dokładnie 500,00 zł")
        void discountStartsAtExactly500() {
            assertEquals("created ZAM-1 total=475.00", newApp().post(form("C1", "P1:1:500.00")).body());
        }

        @Test
        @DisplayName("499,99 zł bez rabatu")
        void noDiscountJustBelow500() {
            assertEquals("created ZAM-1 total=499.99", newApp().post(form("C1", "P1:1:499.99")).body());
        }

        @Test
        @DisplayName("wartość po rabacie zaokrąglana do groszy w górę od połowy")
        void discountedTotalRoundsHalfUp() {
            assertEquals("created ZAM-1 total=475.01", newApp().post(form("C1", "P1:1:500.01")).body());
        }

        @Test
        @DisplayName("brak klienta: 400 i nic nie zapisano")
        void missingCustomerIsRejected() {
            OrderApi app = newApp();

            assertEquals(new HttpResponse(400, "missing customer"), app.post(Map.of("lines", "P1:1:1.00")));
            assertEquals(List.of(), app.storedOrders());
        }

        @Test
        @DisplayName("puste zamówienie: 400")
        void emptyOrderIsRejected() {
            assertEquals(new HttpResponse(400, "empty order"), newApp().post(form("C1", "")));
        }

        @Test
        @DisplayName("10 pozycji przechodzi, 11 to „too many lines”")
        void atMostTenLines() {
            OrderApi app = newApp();

            assertEquals(201, app.post(form("C1", lines(10, "P1:1:1.00"))).status());
            assertEquals(new HttpResponse(400, "too many lines"), app.post(form("C1", lines(11, "P1:1:1.00"))));
        }

        @Test
        @DisplayName("ilość od 1 do 50: 0 i 51 odrzucone z kodem produktu")
        void quantityBetweenOneAndFifty() {
            OrderApi app = newApp();

            assertEquals(new HttpResponse(400, "invalid quantity P2"), app.post(form("C1", "P1:1:1.00;P2:0:1.00")));
            assertEquals(new HttpResponse(400, "invalid quantity P1"), app.post(form("C1", "P1:51:1.00")));
            assertEquals(201, app.post(form("C1", "P1:50:1.00")).status());
        }

        @Test
        @DisplayName("kolejność reguł: brak klienta zgłaszany przed złą ilością")
        void missingCustomerReportedBeforeInvalidQuantity() {
            assertEquals("missing customer", newApp().post(form(" ", "P1:0:1.00")).body());
        }

        @Test
        @DisplayName("kolejność warstw: błąd formatu zgłaszany przed regułami zamówienia")
        void badFormatReportedBeforeRules() {
            assertEquals(new HttpResponse(400, "bad line: P1:x:1.00"), newApp().post(form(" ", "P1:x:1.00")));
        }

        @Test
        @DisplayName("odrzucone zamówienie nie zużywa numeru")
        void rejectedOrderDoesNotUseNumber() {
            OrderApi app = newApp();
            app.post(form("C1", "P1:0:1.00"));

            assertEquals("created ZAM-1 total=2.00", app.post(form("C1", "P1:2:1.00")).body());
        }
    }

    @Nested
    @DisplayName("kierunek zależności między warstwami")
    class Layers {
        @Test
        @DisplayName("naruszenia zgadzają się ze stanem bazowym wariantu (zapadka)")
        void layerViolationsMatchBaseline() {
            var layers = SourceDependencies.ofPackage(variantPackage() + ".orders");
            Ratchet.check(layers.violations(ALLOWED_LAYERS), knownViolations());
        }
    }
}
