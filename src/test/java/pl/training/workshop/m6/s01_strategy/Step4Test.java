package pl.training.workshop.m6.s01_strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s01 step4")
final class Step4Test extends CheckoutContractTest {
    @Override
    protected Checkout newCheckout() {
        return new pl.training.workshop.m6.s01_strategy.step4.CheckoutService();
    }

    @Test
    @DisplayName("nazwy metod dostawy występują w jednym miejscu: ShippingPolicies")
    void methodNamesAreChosenInOnePlace() {
        List<String> files = Sources.javaFiles("pl.training.workshop.m6.s01_strategy.step4").stream()
                .filter(file -> Sources.read(file).contains("\"PARCEL_LOCKER\""))
                .map(Path::getFileName)
                .map(Path::toString)
                .toList();
        assertEquals(List.of("ShippingPolicies.java"), files);
    }
}
