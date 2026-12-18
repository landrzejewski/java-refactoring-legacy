package pl.training.workshop.m3.s08_ocp.step3;

import java.math.BigDecimal;

/**
 * Klasa zamknięta na oś "format seansu" (od kroku 2). Cena i etykieta to odczyt danych z
 * {@link Format}, więc dodanie formatu nie zmienia tej klasy ani o znak.
 * <p>Nie jest zamknięta na inne osie, na przykład nową dopłatę za fotel premium, i nie musi: zamykamy
 * tylko oś, która faktycznie się zmienia. Dopłata za okulary {@link #GLASSES} jest jedna dla
 * wszystkich formatów z okularami, dlatego mieszka tutaj, a nie w {@code Format}.
 * <p>Ten plik jest identyczny w kroku 2 i 3 (poza pakietem). Pilnuje tego
 * {@code S08NewFormatTest.step3Adds4dxWithoutTouchingScreeningOffer}.
 */
public final class ScreeningOffer {
    private static final BigDecimal GLASSES = new BigDecimal("3.00");

    public BigDecimal price(String code, boolean ownGlasses) {
        Format format = Format.parse(code);
        BigDecimal glasses = format.needsGlasses() && !ownGlasses ? GLASSES : BigDecimal.ZERO;
        return format.basePrice().add(glasses);
    }

    public String label(String code) {
        return Format.parse(code).label();
    }
}
