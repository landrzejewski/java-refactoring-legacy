package pl.training.workshop.m2.s01_testdoubles;

import pl.training.workshop.shared.Money;

/**
 * Współpracownicy sprzedaży biletów (stabilna część sceny, nie zmieniamy ich w krokach).
 *
 * <p>{@link TicketSale} dostaje wszystkich czterech przez konstruktor. To jest szew (slajd 2.8): dzięki
 * niemu test może podstawić własny obiekt zastępczy w miejsce prawdziwego cennika, banku, bazy i poczty.
 * Każdy współpracownik ma inny charakter i od tego zależy, jak go zastąpić w teście:
 * <ul>
 *   <li>{@link PriceList} tylko odpowiada na pytanie o cenę, niczego nie zmienia w świecie;</li>
 *   <li>{@link PaymentGateway} to system zewnętrzny, w którym skutek (obciążenie karty) widzi klient;</li>
 *   <li>{@link SaleRepository} to nasza własna baza, w której zostaje wynik sprzedaży;</li>
 *   <li>{@link ReceiptSender} wysyła wiadomość na zewnątrz i niczego nie zwraca.</li>
 * </ul>
 */
public final class Ports {
    private Ports() {
    }

    /** Cennik: cena jednego biletu na seans. */
    public interface PriceList {
        Money priceOf(String screeningId);
    }

    /** Bramka płatności: system zewnętrzny, każde wywołanie to prawdziwe obciążenie karty klienta. */
    public interface PaymentGateway {
        /** Obciąża kartę i zwraca numer autoryzacji. */
        String charge(String card, Money amount);
    }

    /** Repozytorium sprzedaży: własna baza aplikacji. */
    public interface SaleRepository {
        /** Zapisuje sprzedaż i zwraca jej numer. */
        String save(Sale sale);
    }

    /** Wysyłka potwierdzeń: e-mail do klienta, nic nie zwraca. */
    public interface ReceiptSender {
        void send(String email, String text);
    }

    /** Zapisana sprzedaż. Rekord, więc dwa obiekty z tymi samymi polami są równe (ważne dla asercji). */
    public record Sale(String screeningId, int tickets, Money total, String authorization) {
    }
}
