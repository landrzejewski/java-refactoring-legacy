package pl.training.workshop.m6.s15b_visitor_sealed.step2;

import java.math.BigDecimal;

/**
 * Pozycja paragonu. {@code accept} to pierwsza połowa podwójnego przekazania (double dispatch):
 * wybiera metodę odwiedzającego według klasy pozycji.
 */
interface Item {
    BigDecimal net();

    <R> R accept(ItemVisitor<R> visitor);
}
