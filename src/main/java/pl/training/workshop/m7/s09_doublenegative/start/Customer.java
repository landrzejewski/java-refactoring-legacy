package pl.training.workshop.m7.s09_doublenegative.start;

/**
 * Start: klient z negatywnie nazwanym komponentem notVip.
 *
 * Co jest nie tak: żeby zapytać "czy klient jest VIP", trzeba napisać !customer.notVip(),
 * czyli zaprzeczyć zaprzeczeniu. Nazwa pola jest też zapisana w konstruktorze kanonicznym:
 * new Customer(email, true) znaczy "NIE jest VIP", co przy czytaniu wywołania łatwo pomylić.
 */
public record Customer(String email, boolean notVip) {
}
