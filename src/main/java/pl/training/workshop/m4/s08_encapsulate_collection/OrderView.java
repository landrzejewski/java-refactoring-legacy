package pl.training.workshop.m4.s08_encapsulate_collection;

import java.util.List;
import java.math.BigDecimal;

/**
 * Kontrakt sceny: publiczne API zamówienia, które istnieje w każdym wariancie. Nie zmieniaj go.
 * To, czy {@code lines()} pozwala na zapis, zmienia się między krokami - patrz README.
 */
public interface OrderView {
    String id();

    List<OrderLine> lines();

    BigDecimal total();

    void setLines(List<OrderLine> lines);

    void ship();

    boolean isShipped();
}
