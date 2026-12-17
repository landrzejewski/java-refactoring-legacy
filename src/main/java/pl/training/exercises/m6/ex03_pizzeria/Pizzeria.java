package pl.training.exercises.m6.ex03_pizzeria;

import java.util.List;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface Pizzeria {

    /** Wycena zamówionej pizzy. Nieznana pozycja, rozmiar albo niedozwolony dodatek: {@link IllegalArgumentException}. */
    Receipt order(PizzaOrder order);

    /** Zestawy lunchowe dnia. */
    List<Receipt> lunchOffer();
}
