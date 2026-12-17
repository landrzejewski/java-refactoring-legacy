package pl.training.exercises.m3.ex03_shop_checkout;

import org.junit.jupiter.api.Nested;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Endpoint powstaje przez korzeń kompozycji {@code ShopApplication.checkout}, więc konstruktory klas
 * w {@code start} możesz zmieniać dowolnie.
 */
class CheckoutTest {

    @Nested
    class Start extends CheckoutContract {
        @Override
        protected CheckoutEndpoint checkout(Database database, MailServer mailServer) {
            return pl.training.exercises.m3.ex03_shop_checkout.start.ShopApplication.checkout(database, mailServer);
        }
    }

    @Nested
    class Solution extends CheckoutContract {
        @Override
        protected CheckoutEndpoint checkout(Database database, MailServer mailServer) {
            return pl.training.exercises.m3.ex03_shop_checkout.solution.ShopApplication.checkout(database, mailServer);
        }
    }
}
