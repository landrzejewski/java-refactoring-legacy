package pl.training.exercises.m7.ex11_shipping_flags;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m7.ex11_shipping_flags.solution.CheckoutShipping;
import pl.training.exercises.m7.ex11_shipping_flags.solution.ReturnPickup;
import pl.training.exercises.m7.ex11_shipping_flags.solution.ShippingService;
import pl.training.exercises.m7.ex11_shipping_flags.solution.ShippingSpeed;

/** Poza kontraktem: kryteria strukturalne „Gotowe, gdy” z README. */
@DisplayName("m7/ex11 solution")
final class SolutionTest extends ShippingContractTest {
    @Override
    protected Shipment shipFromForm(Order order, boolean expressChecked, boolean insuranceChecked) {
        return new CheckoutShipping(new ShippingService()).shipFromForm(order, expressChecked, insuranceChecked);
    }

    @Override
    protected Shipment pickupReturn(Order order) {
        return new ReturnPickup(new ShippingService()).schedule(order);
    }

    @Test
    @DisplayName("ShippingService nie ma metody z dwiema flagami - stara ship(Order, boolean, boolean) usunięta")
    void noMethodWithTwoFlags() {
        List<String> withTwoFlags = Arrays.stream(ShippingService.class.getDeclaredMethods())
                .filter(m -> Arrays.stream(m.getParameterTypes()).filter(t -> t == boolean.class).count() >= 2)
                .map(Method::getName).toList();
        assertEquals(List.of(), withTwoFlags);
    }

    /** Łapie „enum zamiast flagi”, ale nadal przekazywany przez chooseCarrier/price/label z if-ami w środku. */
    @Test
    @DisplayName("szybkość dostawy trafia tylko do ship - nie wędruje przez kolejne metody")
    void speedIsDecidedOnce() {
        List<String> takingSpeed = Arrays.stream(ShippingService.class.getDeclaredMethods())
                .filter(m -> Arrays.asList(m.getParameterTypes()).contains(ShippingSpeed.class))
                .map(Method::getName).toList();
        assertEquals(List.of("ship"), takingSpeed);
    }
}
