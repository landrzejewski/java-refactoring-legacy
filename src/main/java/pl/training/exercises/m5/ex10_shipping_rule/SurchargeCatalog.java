package pl.training.exercises.m5.ex10_shipping_rule;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt ćwiczenia: katalog dopłat do wysyłki. Implementuje go {@code RuleCatalog} (konstruktor bezargumentowy
 * i {@code register(Object)} - nie zmieniaj ich, korzysta z nich moduł magazynu skompilowany osobno).
 */
public interface SurchargeCatalog {
    /** Suma dopłat ze wszystkich reguł obsługujących rzeczywisty typ przesyłki. */
    BigDecimal surchargeFor(Shipment shipment);

    /** Obsługiwane typy w postaci „NazwaReguły -> NazwaTypuPrzesyłki”, posortowane. */
    List<String> supportedTypes();
}
