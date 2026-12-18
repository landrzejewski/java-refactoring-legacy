package pl.training.exercises.m1.ex07_label_printer;

/** Strategie ze slajdu 1.7 („Strategie pośrednie”). */
public enum Strategy {
    LEAVE("pozostawienie"),
    STABILIZE("stabilizacja (testy, monitoring)"),
    LOCAL_REFACTOR("refaktoryzacja lokalna"),
    WRAP("opakowanie interfejsem"),
    STRANGLER("stopniowe zastępowanie"),
    REWRITE("pełne przepisanie");

    private final String label;

    Strategy(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
