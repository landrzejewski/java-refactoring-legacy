package pl.training.exercises.m1.ex01_returns_findings;

/** Rodzaj ustalenia (slajd 1.1). Postępowanie zależy od rodzaju. */
public enum FindingKind {
    DEFECT("naprawa i test odtwarzający błąd"),
    SMELL("analiza w kontekście planowanych zmian"),
    DEBT("spłata, ograniczenie albo tolerancja"),
    RISK("ocena prawdopodobieństwa i skutków"),
    CONSTRAINT("izolacja, negocjacja albo migracja");

    private final String handling;

    FindingKind(String handling) {
        this.handling = handling;
    }

    public String handling() {
        return handling;
    }
}
