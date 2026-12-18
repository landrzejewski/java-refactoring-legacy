package pl.training.workshop.m4.s08_encapsulate_collection;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m4.s08_encapsulate_collection.step1.CartController;
import pl.training.workshop.m4.s08_encapsulate_collection.step1.Order;
import pl.training.workshop.m4.s08_encapsulate_collection.step1.PromotionService;

@DisplayName("m4/s08 step1")
final class Step1Test extends OrderLinesContractTest<Order> {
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
