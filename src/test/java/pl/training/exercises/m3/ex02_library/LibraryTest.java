package pl.training.exercises.m3.ex02_library;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class LibraryTest {

    @Nested
    class Start extends LibraryContract {
        @Override
        protected LibraryDesk desk() {
            return new pl.training.exercises.m3.ex02_library.start.LoanService();
        }
    }

    @Nested
    class Solution extends LibraryContract {
        @Override
        protected LibraryDesk desk() {
            return new pl.training.exercises.m3.ex02_library.solution.LoanService();
        }
    }
}
