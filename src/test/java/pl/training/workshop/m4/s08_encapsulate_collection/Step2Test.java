package pl.training.workshop.m4.s08_encapsulate_collection;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s08_encapsulate_collection.step2.CartController;
import pl.training.workshop.m4.s08_encapsulate_collection.step2.Order;
import pl.training.workshop.m4.s08_encapsulate_collection.step2.PromotionService;

@DisplayName("m4/s08 step2")
final class Step2Test extends OrderLinesContractTest<Order> {
    @Override
    protected Order newOrder(String id) {
        return new Order(id);
    }

    @Override
    protected void addItem(Order order, OrderLine line) {
        new CartController().addItem(order, line);
    }

    @Override
    protected void removeItem(Order order, String sku) {
        new CartController().removeItem(order, sku);
    }

    @Override
    protected void addFreeGift(Order order) {
        new PromotionService().addFreeGift(order);
    }
}
