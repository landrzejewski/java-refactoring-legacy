package pl.training.workshop.m8.s07_adr.start.pricing;

import pl.training.workshop.m8.s07_adr.start.notification.GroupMailer;

/**
 * Start: cennik narusza oba punkty zaakceptowanego ADR-0007.
 * <ul>
 *   <li>R1: sam wysyła powiadomienie, więc zależy od pakietu {@code notification}
 *       (import w linii 3 - tę linię wskazuje test);</li>
 *   <li>R2: liczy kwoty w liczbach zmiennoprzecinkowych zamiast w Money.</li>
 * </ul>
 * Dlaczego to boli: ADR mówi, że cennik ma być czystym obliczeniem, które da się liczyć w cieniu
 * (scena s03) bez wysyłania maili. Dziś każde wywołanie {@code total} dla grupy to efekt uboczny,
 * ukryty w metodzie, której nazwa obiecuje tylko wynik.
 */
public final class TicketPricing {
    private final GroupMailer mailer;

    public TicketPricing(GroupMailer mailer) {
        this.mailer = mailer;
    }

    public double total(String organizer, int tickets, double unitPrice) {
        double sum = unitPrice * tickets;
        if (tickets >= 10) {
            sum = sum - sum * 0.10;
            mailer.groupDiscountGranted(organizer, tickets); // efekt uboczny w środku obliczenia
        }
        return Math.round(sum * 100) / 100.0;
    }
}
