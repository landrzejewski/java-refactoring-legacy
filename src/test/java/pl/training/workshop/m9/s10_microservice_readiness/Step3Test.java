package pl.training.workshop.m9.s10_microservice_readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.s10_microservice_readiness.step3.ShopApp;

/**
 * Krok 3 dodaje trasę dusiciela z weryfikacją w cieniu. Oprócz kontraktu: testy cienia i przełączania ruchu,
 * których nie ma we wcześniejszych krokach, bo nie było tam trasy.
 */
@DisplayName("m9/s10 step3")
final class Step3Test extends LoyaltyExtractionContractTest {
    @Override
    protected Shop newShop(Transport transport) {
        return new ShopApp(transport);
    }

    @Override
    protected String variantPackage() {
        return SCENE + ".step3";
    }

    @Override
    protected LoyaltyPort remoteClient(Transport transport) {
        return new pl.training.workshop.m9.s10_microservice_readiness.step3.loyaltyclient.RemoteLoyaltyClient(transport);
    }

    @Override
    protected boolean resilientClient() {
        return true;
    }

    @Test
    @DisplayName("cień: rozbieżność usługi zdalnej jest raportowana, a wynik płatności daje moduł w procesie")
    void shadowReportsDiscrepancy() {
        remoteService.roundHalfUp();
        Shop shop = newShop(network);

        PaymentOutcome outcome = shop.pay("ZAM-1", "C1", new BigDecimal("129.99"));

        assertEquals(AwardResult.awarded(12), outcome.loyalty());
        assertEquals(List.of("ZAM-1: w procesie 12, zdalnie 13"), shop.discrepancies());
    }

    /** Pułapka z 8.1: w cieniu nie wykonuje się poleceń ze skutkami - punkty naliczyłyby się w obu miejscach. */
    @Test
    @DisplayName("cień pyta usługę zdalną zapytaniem bez skutków - niczego tam nie nalicza")
    void shadowDoesNotAwardRemotely() {
        Shop shop = newShop(network);
        shop.pay("ZAM-1", "C1", new BigDecimal("129.99"));
        assertEquals(0, remoteService.awardsApplied);
        assertEquals(1, remoteService.quotes);
        assertEquals(List.of(), shop.discrepancies());
    }

    @Test
    @DisplayName("niedostępna usługa w cieniu nie psuje płatności i nie spowalnia jej ponad limit czasu")
    void shadowFailureDoesNotBreakPayment() {
        network.always(Duration.ofSeconds(30));
        Shop shop = newShop(network);

        PaymentOutcome outcome = shop.pay("ZAM-1", "C1", new BigDecimal("129.99"));

        assertEquals(AwardResult.awarded(12), outcome.loyalty());
        assertEquals(12, shop.balance("C1"));
        assertEquals(1, shop.discrepancies().size());
        assertTrue(shop.discrepancies().getFirst().startsWith("ZAM-1: usługa zdalna nie odpowiedziała"));
        assertEquals(Duration.ofSeconds(2), java.time.Duration.between(START, clock.instant()));
    }

    @Test
    @DisplayName("trasa dusiciela: zmigrowany klient trafia do usługi zdalnej, pozostali zostają w procesie")
    void stranglerRoutesMigratedCustomer() {
        Shop shop = newShop(network);
        shop.routeToRemote("C2");

        shop.pay("ZAM-1", "C1", new BigDecimal("129.99"));
        shop.pay("ZAM-2", "C2", new BigDecimal("130.00"));

        assertEquals(12, shop.balance("C1"));
        assertEquals(0, shop.balance("C2"));
        assertEquals(13, remoteService.balance("C2"));
        assertEquals(0, remoteService.balance("C1"));
    }
}
