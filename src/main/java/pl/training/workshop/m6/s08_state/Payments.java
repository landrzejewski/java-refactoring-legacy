package pl.training.workshop.m6.s08_state;

/**
 * Port bramki płatności - efekt zewnętrzny, który może się nie udać.
 *
 * <p>Test podstawia bramkę, która rzuca wyjątek. Dzięki temu widać, w jakiej kolejności
 * rezerwacja obciąża klienta i zmienia status: przy awarii bramki ma zostać NEW.
 */
@FunctionalInterface
public interface Payments {
    void charge(String reservationId);
}
