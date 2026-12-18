package pl.training.workshop.m6.s19_visitor.step1;

/**
 * Krok 1: rola <b>elementu</b> we wzorcu Odwiedzający - pozycja przyjmuje odwiedzającego.
 *
 * <p>{@code accept} to pierwsza połowa podwójnego przekazania (double dispatch): wywołanie
 * {@code item.accept(visitor)} wybiera implementację według klasy pozycji, a ta woła metodę
 * odwiedzającego właściwą dla siebie. Typ {@code R} pozwala każdej operacji zwrócić własny
 * wynik (tekst, kwotę), bez rzutowania.
 */
public interface OrderItem {
    <R> R accept(OrderItemVisitor<R> visitor);
}
