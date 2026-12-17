package pl.training.exercises.m9.ex03_billing_events;

/** Przełączniki awarii dla testów - część kontraktu. Domyślnie nic się nie psuje. */
public final class Faults {

    private boolean loyaltyDown;
    private boolean crashBeforeMarking;

    public void loyaltyDown(boolean down) {
        loyaltyDown = down;
    }

    /** Dostarczanie zdarzeń padnie raz: po przekazaniu zdarzenia odbiorcom, a przed zapisaniem, że je dostarczono. */
    public void crashBeforeMarking() {
        crashBeforeMarking = true;
    }

    /** Wywołuje program lojalnościowy przed naliczeniem punktów. */
    public void checkLoyalty() {
        if (loyaltyDown) {
            throw new IllegalStateException("loyalty is down");
        }
    }

    /** Wywołuje proces dostarczający zdarzenia; zwraca true najwyżej raz po {@link #crashBeforeMarking()}. */
    public boolean crashesNow() {
        boolean crash = crashBeforeMarking;
        crashBeforeMarking = false;
        return crash;
    }
}
