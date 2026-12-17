package pl.training.exercises.m7.ex03_clinic;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class ClinicTest {

    @Nested
    class Start extends ClinicContract {
        @Override
        protected ClinicApi newClinic() {
            return new pl.training.exercises.m7.ex03_clinic.start.ClinicService();
        }
    }

    @Nested
    class Solution extends ClinicContract {
        @Override
        protected ClinicApi newClinic() {
            return new pl.training.exercises.m7.ex03_clinic.solution.ClinicService();
        }
    }
}
