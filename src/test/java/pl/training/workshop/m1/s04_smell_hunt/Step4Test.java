package pl.training.workshop.m1.s04_smell_hunt;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m1.s04_smell_hunt.step4.OrderLine;
import pl.training.workshop.m1.s04_smell_hunt.step4.OrderService;

@DisplayName("m1/s04 step4")
final class Step4Test extends OrderPlacementContractTest {
    @Override
    protected OrderPlacement service() {
        return new pl.training.workshop.m1.s04_smell_hunt.step4.OrderService();
    }

    /** Nowa sygnatura (obiekt parametru) zapisuje ten sam rekord co stara - w starym formacie. */
    @Test
    @DisplayName("nowa sygnatura z OrderLine daje ten sam rekord co stara")
    void parameterObjectSignatureSavesSameRecord() {
        new OrderService().placeOrder("K1", List.of(new OrderLine("EKSPRES", 1)), true, false);
        Object[] order = Db.ORDERS.values().iterator().next();
        assertArrayEquals(new String[] {"EKSPRES"}, (String[]) order[1]);
        assertArrayEquals(new int[] {1}, (int[]) order[2]);
        assertEquals(454.41, (double) order[3], 1e-9);
    }
}
