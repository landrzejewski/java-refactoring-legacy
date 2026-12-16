package pl.training.workshop.m9.s05_domainevents;

/** Przełączniki awarii dla testów (stabilna część sceny). */
public final class Faults {
    private boolean loyaltyDown;
    private boolean crashBeforeMarking;

    public void loyaltyDown(boolean down) {
        loyaltyDown = down;
    }

    /** Proces dostarczający padnie raz: po wysłaniu zdarzenia, a przed zapisaniem, że je wysłał. */
    public void crashBeforeMarking() {
        crashBeforeMarking = true;
    }

    public void checkLoyalty() {
        if (loyaltyDown) {
            throw new IllegalStateException("loyalty is down");
        }
    }

    public boolean crashesNow() {
        boolean crash = crashBeforeMarking;
        crashBeforeMarking = false;
        return crash;
    }
}
