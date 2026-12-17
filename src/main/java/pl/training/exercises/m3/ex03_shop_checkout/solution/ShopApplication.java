package pl.training.exercises.m3.ex03_shop_checkout.solution;

import pl.training.exercises.m3.ex03_shop_checkout.CheckoutEndpoint;
import pl.training.exercises.m3.ex03_shop_checkout.Database;
import pl.training.exercises.m3.ex03_shop_checkout.MailServer;
import pl.training.exercises.m3.ex03_shop_checkout.solution.adapter.CheckoutController;
import pl.training.exercises.m3.ex03_shop_checkout.solution.adapter.DatabaseOrderStore;
import pl.training.exercises.m3.ex03_shop_checkout.solution.adapter.DatabaseProductCatalog;
import pl.training.exercises.m3.ex03_shop_checkout.solution.adapter.MailCustomerNotifier;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.PlaceOrder;

/** Korzeń kompozycji: jedyne miejsce, które zna wszystkie elementy i łączy je przy starcie. */
public final class ShopApplication {

    private ShopApplication() {
    }

    public static CheckoutEndpoint checkout(Database database, MailServer mailServer) {
        PlaceOrder placeOrder = new PlaceOrder(
                new DatabaseProductCatalog(database),
                new DatabaseOrderStore(database),
                new MailCustomerNotifier(mailServer));
        return new CheckoutController(placeOrder);
    }
}
