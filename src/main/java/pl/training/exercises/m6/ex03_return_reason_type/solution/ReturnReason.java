package pl.training.exercises.m6.ex03_return_reason_type.solution;

import java.util.Arrays;

/**
 * Powód zwrotu. Wartości przechowują dotychczasowe kody, bo czyta je baza i dział jakości. Zapisujemy
 * {@link #code()}, nigdy {@code name()} ani {@code ordinal()}.
 */
public enum ReturnReason {
    DAMAGED("DMG", "Uszkodzony", true),
    WRONG_ITEM("WRG", "Niezgodny z zamówieniem", true),
    NO_LONGER_NEEDED("NLN", "Rozmyślenie", false);

    private final String code;
    private final String label;
    private final boolean shopPaysShipping;

    ReturnReason(String code, String label, boolean shopPaysShipping) {
        this.code = code;
        this.label = label;
        this.shopPaysShipping = shopPaysShipping;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public boolean shopPaysShipping() {
        return shopPaysShipping;
    }

    /**
     * Tłumaczenie kodu z bazy, raz, przy odczycie. Nieznany kod (także {@code "dmg"} małymi literami) traktujemy
     * jak {@link #NO_LONGER_NEEDED}, bo tak działał stary kod. Odrzucanie takich wierszy to osobna decyzja.
     */
    public static ReturnReason fromCode(String code) {
        return Arrays.stream(values()).filter(reason -> reason.code.equals(code)).findFirst().orElse(NO_LONGER_NEEDED);
    }
}
