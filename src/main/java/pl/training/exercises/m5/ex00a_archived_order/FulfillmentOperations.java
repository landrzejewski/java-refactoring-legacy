package pl.training.exercises.m5.ex00a_archived_order;

import java.math.BigDecimal;
import java.util.List;

/** Kontrakt ćwiczenia: dział realizacji zamówień. Konstruktor {@code Fulfillment(Courier)} - nie zmieniaj sygnatury. */
public interface FulfillmentOperations {
    OrderOperations place(String number, String address, List<BigDecimal> lineAmounts);

    HistoricalOrder importHistorical(String number, int year, List<BigDecimal> lineAmounts);

    /** Zleca odbiór wszystkich niewysłanych zamówień i zwraca ich liczbę. Zamówienia historyczne są pomijane. */
    int shipAll();

    /** Przychód z zamówień historycznych danego roku. */
    BigDecimal revenue(int year);
}
