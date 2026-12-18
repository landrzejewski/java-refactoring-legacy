package pl.training.workshop.m3.s08_ocp.step3;

import java.math.BigDecimal;

/**
 * Krok 3 (rozwiązanie): nowy format 4DX (45.00, wymaga okularów, etykieta "4DX - ruchome fotele")
 * to jedna nowa stała. {@code ScreeningOffer} nie zmieniła się ani o znak: to jest OCP na wybranej
 * osi.
 * <p>Uczciwie: zmieniamy plik {@code Format}, ale to celowe miejsce rozszerzeń, czyli katalog
 * wariantów. Stabilna część, która z niego korzysta, pozostaje zamknięta. Gdyby formaty różniły się
 * algorytmem (np. dynamiczna cena 4DX), lepsza byłaby osobna klasa na format za interfejsem.
 */
public enum Format {
    TWO_D("2D", new BigDecimal("25.00"), false, "2D"),
    THREE_D("3D", new BigDecimal("32.00"), true, "3D - okulary"),
    IMAX("IMAX", new BigDecimal("40.00"), false, "IMAX - ekran laserowy"),
    FOUR_DX("4DX", new BigDecimal("45.00"), true, "4DX - ruchome fotele");

    private final String code;
    private final BigDecimal basePrice;
    private final boolean needsGlasses;
    private final String label;

    Format(String code, BigDecimal basePrice, boolean needsGlasses, String label) {
        this.code = code;
        this.basePrice = basePrice;
        this.needsGlasses = needsGlasses;
        this.label = label;
    }

    public static Format parse(String code) {
        for (Format format : values()) {
            if (format.code.equals(code)) {
                return format;
            }
        }
        throw new IllegalArgumentException("nieznany format: " + code);
    }

    public BigDecimal basePrice() {
        return basePrice;
    }

    public boolean needsGlasses() {
        return needsGlasses;
    }

    public String label() {
        return label;
    }
}
