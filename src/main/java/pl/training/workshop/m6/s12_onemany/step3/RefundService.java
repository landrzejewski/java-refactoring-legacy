package pl.training.workshop.m6.s12_onemany.step3;

import java.time.LocalDateTime;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: po migracji klientów stare metody usunięte (Remove Dead Code) - został jeden kontrakt.
 *
 * <p>Serwis nie wie, czy dostał jeden bilet, czy drzewo grup. Reguła biletu żyje w liściu,
 * suma w kompozycie, a potrącenie, które dotyczy całej operacji, zostało tutaj.
 *
 * <p>Kiedy ten wzorzec to przesada: jeśli zwrot zawsze dotyczy jednej rezerwacji, a grupy nie
 * mogą się zagnieżdżać, wystarczy jedna metoda przyjmująca listę ({@code refund(List)}), a
 * jeden bilet to lista jednoelementowa. Kompozyt opłaca się, gdy grupy mają własną strukturę
 * (rezerwacja, zamówienie, rodzina) albo różne rodzaje elementów.
 */
public final class RefundService {
    private static final Money FEE = Money.of("3.00");

    public Money refund(Refundable refundable, LocalDateTime now) {
        return refundable.refundableAmount(now).minus(FEE).max(Money.ZERO);
    }
}
