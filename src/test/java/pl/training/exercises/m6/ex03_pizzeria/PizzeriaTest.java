package pl.training.exercises.m6.ex03_pizzeria;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class PizzeriaTest {

    @Nested
    class Start extends PizzeriaContract {
        @Override
        protected Pizzeria pizzeria() {
            return new pl.training.exercises.m6.ex03_pizzeria.start.PizzeriaCounter();
        }
    }

    @Nested
    class Solution extends PizzeriaContract {
        @Override
        protected Pizzeria pizzeria() {
            return new pl.training.exercises.m6.ex03_pizzeria.solution.PizzeriaCounter();
        }
    }
}
