package pl.training.exercises.m4.ex03_restaurant;

import org.junit.jupiter.api.Nested;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Solution sprawdza dodatkowo hermetyzację kolekcji ({@link RestaurantEncapsulationContract}).
 * Po kroku 4 z README zamień w grupie Start {@code RestaurantContract} na {@code RestaurantEncapsulationContract}.
 */
class RestaurantTest {

    @Nested
    class Start extends RestaurantContract {
        @Override
        protected ReservationBook newRestaurant() {
            return new pl.training.exercises.m4.ex03_restaurant.start.Restaurant();
        }
    }

    @Nested
    class Solution extends RestaurantEncapsulationContract {
        @Override
        protected ReservationBook newRestaurant() {
            return new pl.training.exercises.m4.ex03_restaurant.solution.Restaurant();
        }
    }
}
