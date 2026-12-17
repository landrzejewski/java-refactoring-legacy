package pl.training.exercises.m3.ex03_shop_checkout.solution.adapter;

import pl.training.exercises.m3.ex03_shop_checkout.MailServer;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.CustomerNotifier;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.PlacedOrder;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Order;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.OrderLine;

/** Adapter wyjściowy: treść i wysyłka maila z potwierdzeniem. */
public final class MailCustomerNotifier implements CustomerNotifier {

    private static final String SENDER = "sklep@example.com";

    private final MailServer mailServer;

    public MailCustomerNotifier(MailServer mailServer) {
        this.mailServer = mailServer;
    }

    @Override
    public void orderPlaced(PlacedOrder placed) {
        mailServer.send(SENDER, placed.email(), "Potwierdzenie zamowienia " + placed.number(), body(placed));
    }

    private static String body(PlacedOrder placed) {
        Order order = placed.order();
        StringBuilder body = new StringBuilder("Dziekujemy za zamowienie " + placed.number() + "\n");
        for (OrderLine line : order.lines()) {
            body.append(line.product().name()).append(" x").append(line.quantity())
                    .append(" ").append(line.value()).append("\n");
        }
        return body.append("Wartosc: ").append(order.subtotal()).append("\n")
                .append("Rabat: ").append(order.discount()).append("\n")
                .append("Dostawa: ").append(order.shipping()).append("\n")
                .append("Do zaplaty: ").append(order.total()).append("\n")
                .toString();
    }
}
