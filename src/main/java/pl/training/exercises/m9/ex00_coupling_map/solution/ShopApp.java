package pl.training.exercises.m9.ex00_coupling_map.solution;

import pl.training.exercises.m9.ex00_coupling_map.Database;
import pl.training.exercises.m9.ex00_coupling_map.Shop;
import pl.training.exercises.m9.ex00_coupling_map.solution.customers.CustomerService;
import pl.training.exercises.m9.ex00_coupling_map.solution.notifications.NotificationService;
import pl.training.exercises.m9.ex00_coupling_map.solution.orders.OrderService;
import pl.training.exercises.m9.ex00_coupling_map.solution.shipping.ShippingService;

/** Składa sklep z modułów. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Shop {
    private final CustomerService customers;
    private final OrderService orders;
    private final ShippingService shipping;

    public ShopApp(Database db) {
        this.customers = new CustomerService(db);
        this.orders = new OrderService(db);
        this.shipping = new ShippingService(db, new NotificationService(db));
    }

    @Override
    public void registerCustomer(String customerId, String email, String phone) {
        customers.register(customerId, email, phone);
    }

    @Override
    public String placeOrder(String customerId, String address) {
        return orders.placeOrder(customerId, address);
    }

    @Override
    public void markPaid(String orderId) {
        orders.markPaid(orderId);
    }

    @Override
    public String ship(String orderId) {
        return shipping.ship(orderId);
    }
}
