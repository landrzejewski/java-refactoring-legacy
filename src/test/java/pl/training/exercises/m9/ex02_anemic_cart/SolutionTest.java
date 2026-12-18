package pl.training.exercises.m9.ex02_anemic_cart;

import org.junit.jupiter.api.DisplayName;

/** Rozwiązanie świadomie zmienia zachowanie listy życzeń i kolekcji pozycji - stąd nadpisane hooki. */
@DisplayName("m9/ex02 solution")
final class SolutionTest extends CartContractTest {
    @Override
    protected CartDesk newDesk() {
        return new pl.training.exercises.m9.ex02_anemic_cart.solution.CartDeskApp();
    }

    @Override
    protected boolean wishlistEnforcesRules() {
        return true;
    }

    @Override
    protected boolean itemsAreReadOnly() {
        return true;
    }
}
