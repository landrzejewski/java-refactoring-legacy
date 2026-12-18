package pl.training.exercises.m5.ex10_shipping_rule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Katalog dopłat do wysyłki. Wspólne dla start (Twój kod) i solution. Przesyłki przekazywane jako {@link Shipment}. */
abstract class ShippingRuleContractTest {
    /** Hook: katalog z regułami {@code OversizeParcelRule}, {@code PalletLiftRule}, {@code FuelRule}. */
    protected abstract SurchargeCatalog newCatalogWithAllRules();

    /** Hook: {@code OversizeParcelRule.class}. */
    protected abstract Class<?> oversizeParcelRuleType();

    /** Hook: {@code FuelRule.class}. */
    protected abstract Class<?> fuelRuleType();

    private BigDecimal surchargeFor(Shipment shipment) {
        return newCatalogWithAllRules().surchargeFor(shipment);
    }

    @Nested
    @DisplayName("dopłaty według typu przesyłki")
    class Surcharges {
        @Test
        @DisplayName("paczka 31 kg: dopłata za wagę i paliwowa")
        void heavyParcel() {
            assertEquals(new BigDecimal("29.00"), surchargeFor(new ParcelShipment("P-1", new BigDecimal("31"))));
        }

        @Test
        @DisplayName("paczka dokładnie 30 kg: tylko paliwowa")
        void parcelAtLimit() {
            assertEquals(new BigDecimal("4.00"), surchargeFor(new ParcelShipment("P-2", new BigDecimal("30"))));
        }

        /**
         * Łapie naiwny ruch: {@code ShippingRule<T>} wprowadzony, zanim katalog przestał czytać metody refleksją.
         * Metoda pomostowa {@code surcharge(Shipment)} reguły paczkowej trafia wtedy także do palet.
         */
        @Test
        @DisplayName("paleta z windą: dopłata za windę i paliwowa, bez reguły paczkowej")
        void palletWithLift() {
            assertEquals(new BigDecimal("84.00"), surchargeFor(new PalletShipment("PL-1", true)));
        }

        @Test
        @DisplayName("paleta bez windy: tylko paliwowa")
        void palletWithoutLift() {
            assertEquals(new BigDecimal("4.00"), surchargeFor(new PalletShipment("PL-2", false)));
        }
    }

    @Nested
    @DisplayName("katalog i zgodność")
    class CatalogAndCompatibility {
        @Test
        @DisplayName("każda reguła obsługuje dokładnie jeden typ przesyłki")
        void everyRuleListedOnce() {
            assertEquals(List.of(
                    "FuelRule -> Shipment",
                    "OversizeParcelRule -> ParcelShipment",
                    "PalletLiftRule -> PalletShipment"), newCatalogWithAllRules().supportedTypes());
        }

        @Test
        @DisplayName("register(Object) istnieje - zgodność binarna z modułem magazynu")
        void oldEntryPointStillExists() throws NoSuchMethodException {
            assertNotNull(newCatalogWithAllRules().getClass().getMethod("register", Object.class));
        }

        @Test
        @DisplayName("metoda pomostowa surcharge(Shipment) istnieje dokładnie wtedy, gdy reguła jest generyczna")
        void bridgeMethodAppearsWithGenericInterface() {
            Class<?> parcelRule = oversizeParcelRuleType();
            boolean generic = Arrays.stream(parcelRule.getGenericInterfaces()).anyMatch(ParameterizedType.class::isInstance);
            assertEquals(generic, hasBridgeSurcharge(parcelRule));
            assertFalse(hasBridgeSurcharge(fuelRuleType()));
        }
    }

    private static boolean hasBridgeSurcharge(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods()).anyMatch(m -> m.getName().equals("surcharge")
                && m.isBridge() && m.getParameterTypes()[0] == Shipment.class);
    }
}
