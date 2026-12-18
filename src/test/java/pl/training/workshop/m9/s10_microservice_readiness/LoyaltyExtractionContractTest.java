package pl.training.workshop.m9.s10_microservice_readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.SourceDependencies;

/**
 * Kontrakt przygotowania modułu lojalności do wydzielenia (slajd 9.10). Czas płynie wyłącznie na fałszywym
 * zegarze, który przesuwa symulowana sieć - testy nie czekają naprawdę.
 *
 * <p>Część „sklep” obowiązuje każdy wariant. Część „zdalny klient” dotyczy klienta, który powstaje w step1,
 * więc w start jest pomijana (hook {@link #remoteClient} zwraca {@code null}). Hook {@link #resilientClient}
 * rozgałęzia oczekiwania: step1 to klient naiwny, od step2 klient z limitem czasu, ponowieniem i kluczem.
 */
abstract class LoyaltyExtractionContractTest {
    static final String SCENE = "pl.training.workshop.m9.s10_microservice_readiness";
    static final Instant START = Instant.parse("2026-03-14T10:15:00Z");

    final ManualClock clock = new ManualClock(START);
    final FakeLoyaltyService remoteService = new FakeLoyaltyService();
    final SimulatedTransport network = new SimulatedTransport(clock, remoteService);

    /** Hook wariantu: {@code new ShopApp(transport)}. */
    protected abstract Shop newShop(Transport transport);

    /** Hook wariantu: pakiet Javy wariantu. */
    protected abstract String variantPackage();

    /** Hook wariantu: zdalny klient lojalności albo {@code null}, gdy jeszcze go nie ma. */
    protected LoyaltyPort remoteClient(Transport transport) {
        return null;
    }

    /** Czy zdalny klient ma limit czasu, ograniczone ponowienie i klucz idempotentności (od step2). */
    protected boolean resilientClient() {
        return false;
    }

    private Duration elapsed() {
        return Duration.between(START, clock.instant());
    }

    @Nested
    @DisplayName("sklep")
    class ShopBehaviour {
        @Test
        @DisplayName("płatność nalicza 1 pkt za każde pełne 10 zł: 129.99 -> 12, 130.00 -> 13")
        void paymentAwardsPointsForFullTenZloty() {
            Shop shop = newShop(network);
            assertEquals(AwardResult.awarded(12), shop.pay("ZAM-1", "C1", new BigDecimal("129.99")).loyalty());
            assertEquals(AwardResult.awarded(13), shop.pay("ZAM-2", "C2", new BigDecimal("130.00")).loyalty());
            assertEquals(12, shop.balance("C1"));
            assertEquals(13, shop.balance("C2"));
        }

        @Test
        @DisplayName("saldo sumuje punkty z kolejnych płatności")
        void balanceAccumulates() {
            Shop shop = newShop(network);
            shop.pay("ZAM-1", "C1", new BigDecimal("50.00"));
            shop.pay("ZAM-2", "C1", new BigDecimal("9.99"));
            shop.pay("ZAM-3", "C1", new BigDecimal("75.10"));
            assertEquals(12, shop.balance("C1"));
        }

        /**
         * Gotowy moduł nie zna wnętrz innych: płatności, lojalność, zdalny klient i trasa rozmawiają tylko przez
         * port z pakietu sceny, a składa je {@code ShopApp}. Łapie naiwny zdalny adapter, który np. czyta
         * {@code loyalty.PointsLedger}, żeby „szybciej” podać saldo - to byłby rozproszony monolit.
         */
        @Test
        @DisplayName("żaden moduł nie używa klas innego modułu (zdalny adapter nie dotyka cudzych tabel)")
        void modulesUseNoForeignTypes() {
            assertEquals(Set.of(), SourceDependencies.ofPackage(variantPackage()).typeViolations(Map.of()));
        }
    }

    @Nested
    @DisplayName("zdalny klient")
    class RemoteClient {
        private LoyaltyPort client() {
            LoyaltyPort client = remoteClient(network);
            assumeTrue(client != null, "zdalny klient powstaje w step1");
            return client;
        }

        @Test
        @DisplayName("nalicza punkty po stronie usługi i zwraca jej wynik; wywołanie zajmuje czas sieci")
        void awardsRemotelyAndTakesNetworkTime() {
            LoyaltyPort client = client();
            network.always(Duration.ofMillis(80));
            assertEquals(AwardResult.awarded(12), client.award("ZAM-1", "C1", new BigDecimal("129.99")));
            assertEquals(12, remoteService.balance("C1"));
            assertEquals(Duration.ofMillis(80), elapsed(), "opóźnienie nie jest zerowe");
        }

        /** Naiwny klient (step1) zakłada, że sieć jest niezawodna: awaria przerywa płatność. */
        @Test
        @DisplayName("awaria sieci: step1 przerywa operację, od step2 wynik zastępczy „w toku” po 3 próbach")
        void networkFailure() {
            LoyaltyPort client = client();
            network.always(SimulatedTransport.FAILURE);
            if (resilientClient()) {
                assertEquals(AwardResult.pendingAward(), client.award("ZAM-1", "C1", new BigDecimal("129.99")));
                assertEquals(3, network.calls, "ponowienia są ograniczone");
            } else {
                assertThrows(TransportException.class, () -> client.award("ZAM-1", "C1", new BigDecimal("129.99")));
                assertEquals(1, network.calls);
            }
            assertEquals(0, remoteService.balance("C1"));
        }

        /** Bez limitu czasu wolna usługa spowalnia płatność dowolnie. Limit czasu ogranicza czekanie do 3 x 2 s. */
        @Test
        @DisplayName("wolna usługa: step1 czeka 30 s, od step2 rezygnuje po 3 x 2 s i nalicza punkty raz")
        void slowServiceIsCutOffByTimeout() {
            LoyaltyPort client = client();
            network.always(Duration.ofSeconds(30));
            AwardResult result = client.award("ZAM-1", "C1", new BigDecimal("129.99"));
            if (resilientClient()) {
                assertEquals(AwardResult.pendingAward(), result);
                assertEquals(Duration.ofSeconds(6), elapsed());
            } else {
                assertEquals(AwardResult.awarded(12), result);
                assertEquals(Duration.ofSeconds(30), elapsed());
            }
            assertEquals(12, remoteService.balance("C1"), "usługa przetworzyła żądanie, choć odpowiedź nie dotarła");
        }

        /**
         * Pułapka: ponowienie bez klucza idempotentności (albo z kluczem zależnym od próby, np. losowym)
         * nalicza punkty dwa razy, bo pierwsze żądanie dotarło, zgubiła się tylko odpowiedź.
         */
        @Test
        @DisplayName("ponowienie po zgubionej odpowiedzi nie nalicza punktów podwójnie")
        void retryAfterLostResponseAwardsOnce() {
            assumeTrue(resilientClient(), "ponowienia od step2");
            LoyaltyPort client = client();
            network.then(Duration.ofSeconds(5), Duration.ofMillis(50));
            assertEquals(AwardResult.awarded(12), client.award("ZAM-1", "C1", new BigDecimal("129.99")));
            assertEquals(2, network.calls);
            assertEquals(12, remoteService.balance("C1"));
            assertEquals(1, remoteService.awardsApplied);
        }

        @Test
        @DisplayName("ten sam klucz dla tego samego zamówienia: ponowna płatność ZAM-1 nie dubluje punktów")
        void sameOrderSameKey() {
            assumeTrue(resilientClient(), "klucz idempotentności od step2");
            LoyaltyPort client = client();
            client.award("ZAM-1", "C1", new BigDecimal("129.99"));
            client.award("ZAM-1", "C1", new BigDecimal("129.99"));
            client.award("ZAM-2", "C1", new BigDecimal("129.99"));
            assertEquals(24, remoteService.balance("C1"));
        }
    }
}
