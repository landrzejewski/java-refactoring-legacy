package pl.training.workshop.m8.s09_stagedrollout.step3;

/**
 * Krok 3 (bez zmian od kroku 1): router deleguje decyzję do jawnej polityki.
 * Zmienia się tylko {@link RolloutPolicy}.
 */
public final class CheckoutRouter {
    private final RolloutPolicy policy;

    public CheckoutRouter() {
        this(RolloutPolicy.current());
    }

    public CheckoutRouter(RolloutPolicy policy) {
        this.policy = policy;
    }

    public boolean useNewCheckout(String email) {
        return policy.allows(email);
    }
}
