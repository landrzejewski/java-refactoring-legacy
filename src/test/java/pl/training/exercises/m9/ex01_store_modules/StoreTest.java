package pl.training.exercises.m9.ex01_store_modules;

import org.junit.jupiter.api.Nested;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Grupa SolutionBoundaries sprawdza granice modułów w rozwiązaniu. Na koniec ćwiczenia odkomentuj linię
 * StartBoundaries, żeby ta sama kontrola objęła Twój kod.
 */
class StoreTest {

    @Nested
    class Start extends StoreContract {
        @Override
        protected StoreApi store() {
            return pl.training.exercises.m9.ex01_store_modules.start.StoreApplication.create();
        }
    }

    // @Nested class StartBoundaries extends StoreBoundaries { @Override protected String modulesRoot() { return "pl.training.exercises.m9.ex01_store_modules.start"; } }

    @Nested
    class Solution extends StoreContract {
        @Override
        protected StoreApi store() {
            return pl.training.exercises.m9.ex01_store_modules.solution.StoreApplication.create();
        }
    }

    @Nested
    class SolutionBoundaries extends StoreBoundaries {
        @Override
        protected String modulesRoot() {
            return "pl.training.exercises.m9.ex01_store_modules.solution";
        }
    }
}
