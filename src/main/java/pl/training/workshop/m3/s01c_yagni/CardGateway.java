package pl.training.workshop.m3.s01c_yagni;

import java.math.BigDecimal;

/**
 * Port bramki kartowej. Zostaje we wszystkich wariantach: testy podstawiają za niego dublera, a reguły
 * płatności nie zależą przez niego od klienta HTTP operatora (DIP, slajd 3.2). To nie jest abstrakcja
 * „na zapas”. Nie zmieniaj.
 */
public interface CardGateway {
    /** Obciąża kartę i zwraca identyfikator transakcji. Odmowa: {@link IllegalStateException}. */
    String charge(String orderId, BigDecimal amount);
}
