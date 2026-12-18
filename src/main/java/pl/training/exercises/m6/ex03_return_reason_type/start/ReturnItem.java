package pl.training.exercises.m6.ex03_return_reason_type.start;

/**
 * Zwracany towar. Powód zwrotu to kod typu zapisany napisem: kompilator przyjmie każdy {@code String},
 * także literówkę, a etykieta opisze nieznany kod jako „Rozmyślenie”. Tu pracujesz.
 */
public class ReturnItem {
    public static final String DAMAGED = "DMG";
    public static final String WRONG_ITEM = "WRG";
    public static final String NO_LONGER_NEEDED = "NLN";

    private final String id;
    private String reason;

    public ReturnItem(String id, String reason) {
        this.id = id;
        this.reason = reason;
    }

    public String getId() {
        return id;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public static String label(String reason) {
        return switch (reason) {
            case "DMG" -> "Uszkodzony";
            case "WRG" -> "Niezgodny z zamówieniem";
            default -> "Rozmyślenie";
        };
    }
}
