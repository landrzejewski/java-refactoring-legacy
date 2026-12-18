package pl.training.workshop.m3.s08_ocp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * Nowy format 4DX to zmiana zachowania, więc bez start (edytowanego na żywo):
 * w kroku 2 nieznany, w kroku 3 obsłużony. Teza OCP ma dwie połowy i obie sprawdzamy:
 * "otwarta" - 4DX działa; "zamknięta" - plik ScreeningOffer z kroku 3 jest identyczny
 * jak w kroku 2 (poza deklaracją pakietu), czyli rozszerzenie nie dotknęło stabilnej części.
 */
final class S08NewFormatTest {
    private static final Path SCENE = Path.of("src/main/java/pl/training/workshop/m3/s08_ocp");

    @Test
    void step2DoesNotKnow4dxYet() {
        assertThrows(IllegalArgumentException.class,
                () -> new pl.training.workshop.m3.s08_ocp.step2.ScreeningOffer().price("4DX", false));
    }

    @Test
    void step3Prices4dxWithGlasses() {
        var offer = new pl.training.workshop.m3.s08_ocp.step3.ScreeningOffer();
        assertEquals(new BigDecimal("48.00"), offer.price("4DX", false));
        assertEquals(new BigDecimal("45.00"), offer.price("4DX", true));
        assertEquals("4DX - ruchome fotele", offer.label("4DX"));
    }

    @Test
    void step3Adds4dxWithoutTouchingScreeningOffer() throws IOException {
        assertEquals(screeningOfferWithoutPackage("step2"), screeningOfferWithoutPackage("step3"),
                "4DX ma byc dopisany tylko w Format - ScreeningOffer nie moze zmienic sie ani o znak");
    }

    private static String screeningOfferWithoutPackage(String step) throws IOException {
        return Files.readString(SCENE.resolve(step).resolve("ScreeningOffer.java"))
                .replaceFirst("package [^;]+;", "");
    }
}
