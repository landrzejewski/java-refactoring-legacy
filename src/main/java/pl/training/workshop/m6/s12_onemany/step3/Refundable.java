package pl.training.workshop.m6.s12_onemany.step3;

import java.time.LocalDateTime;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: komponent Kompozytu - wspólny kontrakt "jednego" i "wielu".
 *
 * <p>Zwraca kwotę do zwrotu <b>przed</b> potrąceniem. Potrącenie celowo nie należy do tego
 * kontraktu: gdyby każdy element odejmował 3.00 sam, grupa trzech biletów zapłaciłaby
 * 9.00. {@code sealed} zamyka listę implementacji: liść {@link SingleTicket} i kompozyt
 * {@link TicketGroup}.
 */
public sealed interface Refundable permits SingleTicket, TicketGroup {
    Money refundableAmount(LocalDateTime now);
}
