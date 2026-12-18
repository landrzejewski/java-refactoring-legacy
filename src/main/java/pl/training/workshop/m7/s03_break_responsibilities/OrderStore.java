package pl.training.workshop.m7.s03_break_responsibilities;

import java.math.BigDecimal;

/** Zapis złożonych zamówień. Może zgłosić wyjątek (np. awaria bazy). Nie zmieniaj. */
public interface OrderStore {
    void save(String customerEmail, BigDecimal total);
}
