package pl.training.exercises.m5.ex09_delivery_option;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex09_delivery_option.start.CostEstimator;
import pl.training.exercises.m5.ex09_delivery_option.start.Courier;
import pl.training.exercises.m5.ex09_delivery_option.start.DeliveryOption;
import pl.training.exercises.m5.ex09_delivery_option.start.EtaEstimator;
import pl.training.exercises.m5.ex09_delivery_option.start.Locker;
import pl.training.exercises.m5.ex09_delivery_option.start.Pickup;

@DisplayName("m5/ex09 start")
final class StartTest extends DeliveryOptionContractTest<DeliveryOption> {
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
}
