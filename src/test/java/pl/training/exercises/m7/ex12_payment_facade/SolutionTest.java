package pl.training.exercises.m7.ex12_payment_facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m7.ex12_payment_facade.solution.checkout.CheckoutService;
import pl.training.exercises.m7.ex12_payment_facade.solution.checkout.OrderTracking;
import pl.training.exercises.m7.ex12_payment_facade.solution.payments.PaymentFacade;
import pl.training.support.Sources;

/** Poza kontraktem: fasada modułu zostaje, ale nie odsłania już operatora. */
@DisplayName("m7/ex12 solution")
final class SolutionTest extends PaymentFacadeContractTest {
    @Override
    protected String pay(PaymentGateway gateway, String orderId, BigDecimal amount) {
        return new CheckoutService(new PaymentFacade(gateway)).pay(orderId, amount);
    }

    @Override
    protected String paymentStatus(PaymentGateway gateway, String authorizationId) {
        return new OrderTracking(new PaymentFacade(gateway)).paymentStatus(authorizationId);
    }

    @Test
    @DisplayName("fasada nie ma publicznej metody zwracającej PaymentGateway")
    void facadeDoesNotLeakGateway() {
        List<String> leaking = Arrays.stream(PaymentFacade.class.getMethods())
                .filter(m -> m.getReturnType() == PaymentGateway.class)
                .map(Method::getName).toList();
        assertEquals(List.of(), leaking);
    }

    @Test
    @DisplayName("kod kasy nie sięga do operatora ani przez gateway(), ani przez import PaymentGateway")
    void checkoutTalksOnlyToFacade() {
        for (Path file : Sources.javaFiles("pl.training.exercises.m7.ex12_payment_facade.solution.checkout")) {
            String source = Sources.read(file);
            assertFalse(source.contains("gateway()"), file.toString());
            assertFalse(source.contains("import pl.training.exercises.m7.ex12_payment_facade.PaymentGateway;"), file.toString());
        }
    }
}
