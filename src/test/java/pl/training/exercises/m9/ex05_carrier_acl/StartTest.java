package pl.training.exercises.m9.ex05_carrier_acl;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m9/ex05 start")
final class StartTest extends CarrierAclContractTest {
    @Override
    protected ShippingOperations newShipping() {
        return new pl.training.exercises.m9.ex05_carrier_acl.start.ShippingDesk();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex05_carrier_acl.start";
    }

    // stan bazowy: moduł wysyłki jest konformistą - kody przewoźnika są w trzech klasach
    @Override
    protected Set<String> filesKnowingCarrierCodes() {
        return Set.of("CustomerMessages", "ReturnPolicy", "ShipmentService");
    }

    @Override
    protected Set<String> filesKnowingCarrierEvent() {
        return Set.of("CustomerMessages", "ReturnPolicy", "ShipmentService", "ShippingDesk");
    }
}
