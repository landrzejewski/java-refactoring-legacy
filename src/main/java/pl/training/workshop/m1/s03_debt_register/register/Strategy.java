package pl.training.workshop.m1.s03_debt_register.register;

/** Strategie postępowania z długiem (slajd 1.3, „Strategie postępowania z długiem”). */
public enum Strategy {
    REPAY("spłata", "częste zmiany, wysokie odsetki"),
    CONTAIN("ograniczenie", "spłata jest zbyt droga lub ryzykowna"),
    /** Wymaga wiedzy o tańszej ścieżce zmiany - tej decyzji nie da się wyliczyć z liczb rejestru. */
    WORK_AROUND("obejście", "istnieje tańsza ścieżka zmiany"),
    TOLERATE("tolerowanie", "niskie odsetki albo system do wyłączenia"),
    OBSERVE("obserwacja", "nie wiadomo, czy obszar będzie zmieniany");

    private final String label;
    private final String when;

    Strategy(String label, String when) {
        this.label = label;
        this.when = when;
    }

    public String label() {
        return label;
    }

    public String when() {
        return when;
    }
}
