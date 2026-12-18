package pl.training.exercises.m5.ex09_delivery_option;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex09_delivery_option.solution.CostEstimator;
import pl.training.exercises.m5.ex09_delivery_option.solution.Courier;
import pl.training.exercises.m5.ex09_delivery_option.solution.DeliveryOption;
import pl.training.exercises.m5.ex09_delivery_option.solution.EtaEstimator;
import pl.training.exercises.m5.ex09_delivery_option.solution.Locker;
import pl.training.exercises.m5.ex09_delivery_option.solution.Pickup;

@DisplayName("m5/ex09 solution")
final class SolutionTest extends DeliveryOptionContractTest<DeliveryOption> {
    @Override
    protected Class<DeliveryOption> optionType() {
        return DeliveryOption.class;
    }

    @Override
    protected DeliveryOption courier(String address) {
        return new Courier(address);
    }

    @Override
    protected DeliveryOption locker(String lockerId) {
        return new Locker(lockerId);
    }

    @Override
    protected DeliveryOption pickup(String storeId) {
        return new Pickup(storeId);
    }

    @Override
    protected int etaDays(DeliveryOption option) {
        return new EtaEstimator().days(option);
    }

    @Override
    protected BigDecimal cost(DeliveryOption option) {
        return new CostEstimator().cost(option);
    }

    @Override
    protected Set<String> classesWithExhaustiveSwitch() {
        return Set.of("EtaEstimator", "CostEstimator");
    }
}
