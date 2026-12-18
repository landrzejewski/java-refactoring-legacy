package pl.training.workshop.m6.s19_visitor.step2;

/** Krok 2: bez zmian względem kroku 1 - element przyjmuje odwiedzającego (double dispatch). */
public interface OrderItem {
    <R> R accept(OrderItemVisitor<R> visitor);
}
