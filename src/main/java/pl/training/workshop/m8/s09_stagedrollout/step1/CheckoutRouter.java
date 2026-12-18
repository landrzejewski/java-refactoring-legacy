package pl.training.workshop.m8.s09_stagedrollout.step1;

/**
 * Krok 1: router deleguje decyzję do jawnej polityki {@link RolloutPolicy} podanej w konstruktorze.
 * <p>
 * Co się zmieniło: stała i warunek zniknęły z routera, a {@code useNewCheckout} tylko pyta politykę.
 * Konstruktor bez parametrów używa {@link RolloutPolicy#current()}, więc z dotychczasowymi
 * ustawieniami kieruje klientów tak samo jak start. Router nie zmieni się już w kolejnych krokach.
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
