package pl.training.workshop.m9.s04_layers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.s04_layers.step3.orders.domain.Order;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderLine;
import pl.training.workshop.m9.s04_layers.step3.orders.domain.OrderRejected;

@DisplayName("m9/s04 step3")
final class Step3Test extends LayersContractTest {
    @Override
    protected OrderApi newApp() {
        return new pl.training.workshop.m9.s04_layers.step3.OrderApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s04_layers.step3";
    }

    @Test
    @DisplayName("dziedzina testowana bez infrastruktury: rabat od 500,00 zł")
    void domainRulesWithoutInfrastructure() {
        Order order = Order.place("ZAM-7", "C1", List.of(new OrderLine("P1", 1, new BigDecimal("500.00"))));

        assertEquals(new BigDecimal("475.00"), order.total());
    }

    @Test
    @DisplayName("dziedzina testowana bez infrastruktury: odrzucenie z powodem")
    void domainRejectsWithoutInfrastructure() {
        var error = assertThrows(OrderRejected.class,
                () -> Order.place("ZAM-7", "C1", List.of(new OrderLine("P1", 51, BigDecimal.ONE))));

        assertEquals("invalid quantity P1", error.getMessage());
    }
}
