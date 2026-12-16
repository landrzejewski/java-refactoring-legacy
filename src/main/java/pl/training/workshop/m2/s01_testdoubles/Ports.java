package pl.training.workshop.m2.s01_testdoubles;

import pl.training.workshop.shared.Money;

/** Współpracownicy sprzedaży (stabilna część sceny). W teście każdego z nich zastępuje obiekt zastępczy. */
public final class Ports {
    private Ports() {
    }

    public interface PriceList {
        Money priceOf(String screeningId);
    }

    public interface PaymentGateway {
        /** Obciąża kartę i zwraca numer autoryzacji. */
        String charge(String card, Money amount);
    }

    public interface SaleRepository {
        /** Zapisuje sprzedaż i zwraca jej numer. */
        String save(Sale sale);
    }

    public interface ReceiptSender {
        void send(String email, String text);
    }

    public record Sale(String screeningId, int tickets, Money total, String authorization) {
    }
}
