package pl.training.exercises.m6.ex13_return_lines.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/**
 * Komponent: to, co można zwrócić - jedna pozycja albo grupa pozycji.
 * Zawiera tylko operacje, które naprawdę są sumą po elementach: wartość i przyjęcie na magazyn.
 * Opłata manipulacyjna i przelew NIE należą do komponentu - są naliczane raz na operację (slajd 6.13).
 */
interface Returnable {
    BigDecimal value();

    void restock(Warehouse warehouse);
}
