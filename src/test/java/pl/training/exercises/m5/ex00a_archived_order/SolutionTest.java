package pl.training.exercises.m5.ex00a_archived_order;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex00a_archived_order.solution.ArchivedOrder;
import pl.training.exercises.m5.ex00a_archived_order.solution.Fulfillment;
import pl.training.exercises.m5.ex00a_archived_order.solution.Order;
import pl.training.exercises.m5.ex00a_archived_order.solution.ShippingService;

@DisplayName("m5/ex00a solution")
final class SolutionTest extends ArchivedOrderContractTest {
    @Override
    protected FulfillmentOperations newFulfillment(Courier courier) {
        return new Fulfillment(courier);
    }

    @Override
    protected OrderOperations newOrder(String number, String address, List<BigDecimal> lineAmounts) {
        return new Order(number, address, lineAmounts);
    }

    @Override
    protected HistoricalOrder newArchivedOrder(String number, int year, List<BigDecimal> lineAmounts) {
        return new ArchivedOrder(number, year, lineAmounts);
    }

    @Override
    protected void ship(OrderOperations order, Courier courier) {
        new ShippingService(courier).ship((Order) order);
    }
}
