package pl.training.exercises.m9.ex05_carrier_acl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.Sources;

/** Kontrakt ćwiczenia m9/ex05: zachowanie modułu wysyłki dla każdego kodu przewoźnika i granica modelu dostawcy. */
abstract class CarrierAclContractTest {
    private static final LocalDate DAY = LocalDate.of(2026, 3, 2);

    private ShippingOperations shipping;

    /** Hook wariantu: {@code new ShippingDesk()} z pakietu start albo solution. */
    protected abstract ShippingOperations newShipping();

    /** Hook wariantu: pakiet wariantu. */
    protected abstract String variantPackage();

    /** Stan bazowy: pliki, które znają kody przewoźnika (literał {@code "DLV"}). Docelowo tylko tłumacz. */
    protected Set<String> filesKnowingCarrierCodes() {
        return Set.of("CarrierTranslator");
    }

    /** Stan bazowy: pliki, które znają typ {@code CarrierEvent}. Docelowo punkt wejścia i tłumacz. */
    protected Set<String> filesKnowingCarrierEvent() {
        return Set.of("CarrierTranslator", "ShippingDesk");
    }

    @BeforeEach
    void shipment() {
        shipping = newShipping();
        shipping.ship("O-1", "PX-100");
    }

    private void carrierSends(String code) {
        shipping.onCarrierEvent(new CarrierEvent("PX-100", code, DAY));
    }

    @Nested
    @DisplayName("powiadomienie dla klienta")
    class Messages {
        @Test
        @DisplayName("przed pierwszym zdarzeniem: paczka czeka na kuriera")
        void beforeFirstEvent() {
            assertEquals("Paczka czeka na odbiór przez kuriera", shipping.customerMessage("O-1"));
        }

        @Test
        @DisplayName("odbiór i transport: paczka w drodze")
        void inTransit() {
            carrierSends("PU");
            assertEquals("Paczka w drodze", shipping.customerMessage("O-1"));
            carrierSends("TRN");
            assertEquals("Paczka w drodze", shipping.customerMessage("O-1"));
        }

        @Test
        @DisplayName("każdy pozostały kod ma własny tekst")
        void otherCodes() {
            carrierSends("OFD");
            assertEquals("Kurier doręczy paczkę dzisiaj", shipping.customerMessage("O-1"));
            carrierSends("DLV");
            assertEquals("Paczka doręczona", shipping.customerMessage("O-1"));
            carrierSends("DLP");
            assertEquals("Paczka czeka w paczkomacie", shipping.customerMessage("O-1"));
            carrierSends("EXC");
            assertEquals("Nieudana próba doręczenia, kurier spróbuje ponownie", shipping.customerMessage("O-1"));
            carrierSends("RTS");
            assertEquals("Paczka wraca do sklepu", shipping.customerMessage("O-1"));
        }

        /**
         * Pułapka: przewoźnik dodaje kody bez uprzedzenia (tu {@code HLD} - przesyłka wstrzymana w oddziale).
         * Tłumacz przez {@code ShipmentStatus.valueOf(...)} albo {@code switch} bez gałęzi domyślnej rzuci wyjątek
         * i zatrzyma obsługę wszystkich zdarzeń przewoźnika.
         */
        @Test
        @DisplayName("nieznany kod przewoźnika znaczy „w drodze”, a nie wyjątek")
        void unknownCarrierCodeMeansInTransit() {
            carrierSends("HLD");
            assertEquals("Paczka w drodze", shipping.customerMessage("O-1"));
            assertFalse(shipping.isDelivered("O-1"));
            assertEquals(Optional.empty(), shipping.returnDeadline("O-1"));
        }

        @Test
        @DisplayName("nieznane zamówienie: IllegalArgumentException")
        void unknownShipment() {
            var error = assertThrows(IllegalArgumentException.class, () -> shipping.customerMessage("O-9"));
            assertEquals("unknown shipment O-9", error.getMessage());
        }
    }

    @Nested
    @DisplayName("doręczenie i termin zwrotu")
    class Delivery {
        @Test
        @DisplayName("doręczenie pod drzwi: doręczone, zwrot 14 dni od daty zdarzenia")
        void deliveredToDoor() {
            carrierSends("DLV");
            assertTrue(shipping.isDelivered("O-1"));
            assertEquals(Optional.of(LocalDate.of(2026, 3, 16)), shipping.returnDeadline("O-1"));
        }

        /** Pułapka: tłumacz, który uznaje za doręczenie tylko {@code DLV}, gubi paczkomaty. */
        @Test
        @DisplayName("paczkomat też jest doręczeniem: termin zwrotu biegnie")
        void parcelLockerCountsAsDelivered() {
            carrierSends("DLP");
            assertTrue(shipping.isDelivered("O-1"));
            assertEquals(Optional.of(LocalDate.of(2026, 3, 16)), shipping.returnDeadline("O-1"));
        }

        @Test
        @DisplayName("wydanie kurierowi i nieudana próba to jeszcze nie doręczenie")
        void notYetDelivered() {
            carrierSends("OFD");
            assertFalse(shipping.isDelivered("O-1"));
            carrierSends("EXC");
            assertFalse(shipping.isDelivered("O-1"));
            assertEquals(Optional.empty(), shipping.returnDeadline("O-1"));
        }
    }

    @Nested
    @DisplayName("granica modelu przewoźnika (zapadka)")
    class Boundary {
        @Test
        @DisplayName("kody przewoźnika zna tylko tłumacz")
        void onlyTranslatorKnowsCarrierCodes() {
            Ratchet.check(filesContaining("\"DLV\""), filesKnowingCarrierCodes());
        }

        @Test
        @DisplayName("typ CarrierEvent zna tylko punkt wejścia i tłumacz")
        void onlyEntryPointAndTranslatorKnowCarrierEvent() {
            Ratchet.check(filesContaining("CarrierEvent"), filesKnowingCarrierEvent());
        }
    }

    private Set<String> filesContaining(String text) {
        var result = new TreeSet<String>();
        for (Path file : Sources.javaFiles(variantPackage())) {
            if (Sources.read(file).contains(text)) {
                result.add(file.getFileName().toString().replace(".java", ""));
            }
        }
        return result;
    }
}
