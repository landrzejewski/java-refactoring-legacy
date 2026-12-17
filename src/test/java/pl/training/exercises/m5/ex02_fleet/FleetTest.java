package pl.training.exercises.m5.ex02_fleet;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class FleetTest {

    @Nested
    class Start extends FleetContract {
        @Override
        protected FleetService fleet() {
            return new pl.training.exercises.m5.ex02_fleet.start.FleetOffice();
        }
    }

    @Nested
    class Solution extends FleetContract {
        @Override
        protected FleetService fleet() {
            return new pl.training.exercises.m5.ex02_fleet.solution.FleetOffice();
        }
    }
}
