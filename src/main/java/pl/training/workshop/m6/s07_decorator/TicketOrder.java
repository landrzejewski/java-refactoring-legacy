package pl.training.workshop.m6.s07_decorator;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: zamówienie biletu z dodatkami, wspólne dla start i wszystkich kroków.
 *
 * <p>Dodatki: VIP +10.00, okulary +3.00 dla formatu 3D (chyba że klient ma własne),
 * ubezpieczenie biletu +4.00 (wartość przykładowa). Test buduje bilet zawsze przez
 * {@code TicketAssembler.assemble(order)}, więc ten rekord i assembler to stałe punkty wejścia.
 */
public record TicketOrder(String title, String format, Money base,
                          boolean vip, boolean ownGlasses, boolean insurance) {
}
