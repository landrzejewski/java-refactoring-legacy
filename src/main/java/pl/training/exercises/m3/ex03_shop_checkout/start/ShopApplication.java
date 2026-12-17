package pl.training.exercises.m3.ex03_shop_checkout.start;

import pl.training.exercises.m3.ex03_shop_checkout.CheckoutEndpoint;
import pl.training.exercises.m3.ex03_shop_checkout.Database;
import pl.training.exercises.m3.ex03_shop_checkout.MailServer;

public final class ShopApplication {

    private ShopApplication() {
    }

    public static CheckoutEndpoint checkout(Database database, MailServer mailServer) {
        return new CheckoutController(database, mailServer);
    }
}
