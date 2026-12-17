package pl.training.exercises.m6.ex01_shipping;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class ShippingTest {

    @Nested
    class Start extends ShippingContract {
        @Override
        protected ShippingDesk desk() {
            return new pl.training.exercises.m6.ex01_shipping.start.ShippingService();
        }
    }

    @Nested
    class Solution extends ShippingContract {
        @Override
        protected ShippingDesk desk() {
            return new pl.training.exercises.m6.ex01_shipping.solution.ShippingService();
        }
    }
}
