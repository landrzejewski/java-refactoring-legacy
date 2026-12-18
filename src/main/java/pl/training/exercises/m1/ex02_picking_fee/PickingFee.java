package pl.training.exercises.m1.ex02_picking_fee;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: opłata za kompletację jednego zamówienia. W start nie ma miejsca, które ją liczy. */
@FunctionalInterface
public interface PickingFee {
    BigDecimal fee(int lines, boolean fragile);
}
