package pl.training.workshop.m9.s10_microservice_readiness.step3;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m9.s10_microservice_readiness.PaymentOutcome;
import pl.training.workshop.m9.s10_microservice_readiness.Shop;
import pl.training.workshop.m9.s10_microservice_readiness.Transport;
import pl.training.workshop.m9.s10_microservice_readiness.step3.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s10_microservice_readiness.step3.loyaltyclient.RemoteLoyaltyClient;
import pl.training.workshop.m9.s10_microservice_readiness.step3.payments.PaymentService;
import pl.training.workshop.m9.s10_microservice_readiness.step3.strangler.LoyaltyRouter;

/**
 * Krok 3: płatności rozmawiają z lojalnością przez trasę dusiciela. Domyślnie autorytatywny jest moduł
 * w procesie, a usługa zdalna jest weryfikowana w cieniu; zmigrowani klienci trafiają do usługi zdalnej.
 *
 * <p>Punkt wejścia testów: konstruktor {@code ShopApp(Transport)} - nie zmieniaj go.
 */
public class ShopApp implements Shop {
    private final LoyaltyProgram loyalty = new LoyaltyProgram();
    private final LoyaltyRouter router;
    private final PaymentService payments;

    public ShopApp(Transport transport) {
        router = new LoyaltyRouter(loyalty, new RemoteLoyaltyClient(transport));
        payments = new PaymentService(router);
    }

    @Override
    public PaymentOutcome pay(String orderId, String customerId, BigDecimal total) {
        return payments.pay(orderId, customerId, total);
    }

    @Override
    public int balance(String customerId) {
        return loyalty.balance(customerId);
    }

    @Override
    public List<String> discrepancies() {
        return router.discrepancies();
    }

    @Override
    public void routeToRemote(String customerId) {
        router.routeToRemote(customerId);
    }
}
