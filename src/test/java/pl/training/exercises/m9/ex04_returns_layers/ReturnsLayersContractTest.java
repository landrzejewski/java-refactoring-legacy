package pl.training.exercises.m9.ex04_returns_layers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt ćwiczenia m9/ex04: odpowiedzi kanału HTTP zwrotów i zapisane zwroty są takie same w każdym
 * wariancie. Test warstw czyta podpakiety modułu {@code returns}: dopóki ich nie ma, nie ma czego sprawdzać,
 * a gdy powstaną, od razu pilnuje kierunku zależności (slajd 9.4).
 */
abstract class ReturnsLayersContractTest {
    static final Map<String, Set<String>> ALLOWED_LAYERS = Map.of(
            "api", Set.of("application", "domain"),
            "application", Set.of("domain"),
            "infrastructure", Set.of("application", "domain"),
            "domain", Set.of());

    /** Hook: nowa aplikacja w danym wariancie (zawsze przez {@code new ReturnsApp()}). */
    protected abstract ReturnsApi newApp();

    /** Hook: pakiet wariantu. */
    protected abstract String variantPackage();

    /** Hook: stan bazowy zapadki warstw. */
    protected Set<String> knownViolations() {
        return Set.of();
    }

    static Map<String, String> form(String order, String paid, String days, String reason) {
        var form = new HashMap<String, String>();
        form.put("order", order);
        form.put("paid", paid);
        form.put("days", days);
        form.put("reason", reason);
        return form;
    }

    @Nested
    @DisplayName("kanał HTTP zwrotów")
    class HttpChannel {
        @Test
        @DisplayName("do 14 dni pełny zwrot: 201, numer i zapis")
        void fullRefundWithinFourteenDays() {
            ReturnsApi app = newApp();

            HttpResponse response = app.post(form("ZAM-7", "129.99", "14", "CHANGED_MIND"));

            assertEquals(new HttpResponse(201, "accepted ZW-1 refund=129.99"), response);
            assertEquals(List.of("ZW-1;ZAM-7;129.99"), app.storedReturns());
        }

        @Test
        @DisplayName("od 15. dnia rezygnacja: połowa zaokrąglona w górę od połowy grosza minus 10 zł")
        void halfMinusFeeFromDayFifteen() {
            assertEquals("accepted ZW-1 refund=55.00", newApp().post(form("ZAM-7", "129.99", "15", "CHANGED_MIND")).body());
        }

        @Test
        @DisplayName("uszkodzony towar: pełny zwrot do 30. dnia włącznie")
        void damagedGoodsFullRefundUntilDayThirty() {
            assertEquals("accepted ZW-1 refund=129.99", newApp().post(form("ZAM-7", "129.99", "30", "DAMAGED")).body());
        }

        @Test
        @DisplayName("30. dzień jeszcze przyjęty, 31. to „return period expired”")
        void returnPeriodIsThirtyDays() {
            ReturnsApi app = newApp();

            assertEquals(201, app.post(form("ZAM-7", "129.99", "30", "CHANGED_MIND")).status());
            assertEquals(new HttpResponse(400, "return period expired"),
                    app.post(form("ZAM-7", "129.99", "31", "DAMAGED")));
        }

        @Test
        @DisplayName("zwrot nie bywa ujemny")
        void refundNeverNegative() {
            assertEquals("accepted ZW-1 refund=0.00", newApp().post(form("ZAM-7", "15.00", "20", "CHANGED_MIND")).body());
        }

        @Test
        @DisplayName("brak numeru zamówienia: 400 i nic nie zapisano")
        void missingOrderIsRejected() {
            ReturnsApi app = newApp();

            assertEquals(new HttpResponse(400, "missing order"), app.post(form("", "10.00", "1", "DAMAGED")));
            assertEquals(List.of(), app.storedReturns());
        }

        @Test
        @DisplayName("kolejność reguł: brak zamówienia zgłaszany przed przekroczonym terminem")
        void missingOrderReportedBeforeExpiredPeriod() {
            assertEquals("missing order", newApp().post(form(" ", "10.00", "31", "DAMAGED")).body());
        }

        @Test
        @DisplayName("kolejność warstw: błąd formatu zgłaszany przed regułami zwrotu")
        void badFormatReportedBeforeRules() {
            assertEquals(new HttpResponse(400, "bad days: x"), newApp().post(form(" ", "10.00", "x", "DAMAGED")));
        }

        @Test
        @DisplayName("nieznany powód: 400 z nazwą powodu")
        void unknownReasonIsRejected() {
            assertEquals(new HttpResponse(400, "bad reason: LOST"), newApp().post(form("ZAM-7", "10.00", "1", "LOST")));
        }
    }

    @Nested
    @DisplayName("kierunek zależności między warstwami")
    class Layers {
        @Test
        @DisplayName("naruszenia zgadzają się ze stanem bazowym wariantu (zapadka)")
        void layerViolationsMatchBaseline() {
            var layers = SourceDependencies.ofPackage(variantPackage() + ".returns");
            Ratchet.check(layers.violations(ALLOWED_LAYERS), knownViolations());
        }
    }
}
