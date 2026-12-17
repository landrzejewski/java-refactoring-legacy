package pl.training.exercises.m3.ex01_gympass;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class GymPassTest {

    @Nested
    class Start extends GymPassContract {
        @Override
        protected PassDesk desk() {
            return new pl.training.exercises.m3.ex01_gympass.start.GymDesk();
        }
    }

    @Nested
    class Solution extends GymPassContract {
        @Override
        protected PassDesk desk() {
            return new pl.training.exercises.m3.ex01_gympass.solution.GymDesk();
        }
    }
}
