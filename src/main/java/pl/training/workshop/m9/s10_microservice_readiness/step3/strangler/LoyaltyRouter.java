package pl.training.workshop.m9.s10_microservice_readiness.step3.strangler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pl.training.workshop.m9.s10_microservice_readiness.AwardResult;
import pl.training.workshop.m9.s10_microservice_readiness.LoyaltyPort;
import pl.training.workshop.m9.s10_microservice_readiness.TransportException;

/**
 * Krok 3: trasa dusiciela z weryfikacją w cieniu (punkt 8.1), zbudowana na tym samym porcie.
 *
 * <ul>
 *   <li>Klient niezmigrowany: autorytatywny jest moduł w procesie. Usługę zdalną pytamy w cieniu zapytaniem
 *       bez skutków ({@code quote}), a nie poleceniem {@code award} - inaczej punkty naliczyłyby się dwa razy.
 *       Rozbieżność i niedostępność usługi są raportowane, ale nie zmieniają wyniku płatności.</li>
 *   <li>Klient zmigrowany ({@link #routeToRemote}): punkty nalicza usługa zdalna.</li>
 * </ul>
 */
public class LoyaltyRouter implements LoyaltyPort {
    private final LoyaltyPort inProcess;
    private final LoyaltyPort remote;
    private final Set<String> migratedCustomers = new HashSet<>();
    private final List<String> discrepancies = new ArrayList<>();

    public LoyaltyRouter(LoyaltyPort inProcess, LoyaltyPort remote) {
        this.inProcess = inProcess;
        this.remote = remote;
    }

    public void routeToRemote(String customerId) {
        migratedCustomers.add(customerId);
    }

    @Override
    public AwardResult award(String orderId, String customerId, BigDecimal total) {
        if (migratedCustomers.contains(customerId)) {
            return remote.award(orderId, customerId, total);
        }
        AwardResult result = inProcess.award(orderId, customerId, total);
        compareInShadow(orderId, customerId, total, result.points());
        return result;
    }

    @Override
    public int quote(String customerId, BigDecimal total) {
        return inProcess.quote(customerId, total);
    }

    public List<String> discrepancies() {
        return List.copyOf(discrepancies);
    }

    private void compareInShadow(String orderId, String customerId, BigDecimal total, int expected) {
        try {
            int shadow = remote.quote(customerId, total);
            if (shadow != expected) {
                discrepancies.add(orderId + ": w procesie " + expected + ", zdalnie " + shadow);
            }
        } catch (TransportException e) {
            discrepancies.add(orderId + ": usługa zdalna nie odpowiedziała (" + e.getMessage() + ")");
        }
    }
}
