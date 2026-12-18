package pl.training.exercises.m6.ex10_carrier_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Zachowanie wysyłki u obu kurierów. Wspólne dla start (Twój kod) i solution. */
abstract class ShipmentBookingContractTest {
    final EventLog log = new EventLog();
    InPostResponse inPostResponse = new InPostResponse(0, "IP-123");
    RuntimeException dpdFailure;

    final InPostClient inPost = (reference, weightGrams, postCode) -> {
        log.record("inpost " + reference + " " + weightGrams + "g " + postCode);
        return inPostResponse;
    };

    final DpdClient dpd = parcel -> {
        log.record("dpd " + parcel.reference() + " " + parcel.weightKg() + "kg " + parcel.zip());
        if (dpdFailure != null) {
            throw dpdFailure;
        }
        return "DPD-9";
    };

    protected abstract ShipmentBooking newBooking(Carrier carrier, InPostClient inPost, DpdClient dpd);

    private ShipmentBooking booking(Carrier carrier) {
        return newBooking(carrier, inPost, dpd);
    }

    @Nested
    @DisplayName("InPost (gramy, kod błędu)")
    class InPost {
        @Test
        @DisplayName("InPost dostaje wagę w gramach i kod pocztowy z myślnikiem")
        void sendsGramsAndPostCodeWithDash() {
            assertEquals("IP-123", booking(Carrier.INPOST).ship("ZAM-1", 1500, "00-950"));
            assertEquals(List.of("inpost ZAM-1 1500g 00-950"), log.events());
        }

        @Test
        @DisplayName("kod różny od 0 to odrzucenie z numerem kodu")
        void nonZeroCodeIsRejection() {
            inPostResponse = new InPostResponse(413, null);
            assertEquals("REJECTED: inpost code 413", booking(Carrier.INPOST).ship("ZAM-1", 40000, "00-950"));
        }
    }

    @Nested
    @DisplayName("DPD (kilogramy, wyjątek)")
    class Dpd {
        /** Łapie: {@code weightGrams / 1000} (dzielenie całkowite) - 1500 g staje się 1 kg. */
        @Test
        @DisplayName("1500 g to 1.5 kg, nie 1 kg")
        void gramsAreConvertedToKilogramsExactly() {
            assertEquals("DPD-9", booking(Carrier.DPD).ship("ZAM-1", 1500, "00-950"));
            assertEquals(List.of("dpd ZAM-1 1.5kg 00950"), log.events());
        }

        @Test
        @DisplayName("lekka paczka: 250 g to 0.25 kg")
        void lightParcel() {
            booking(Carrier.DPD).ship("ZAM-1", 250, "61-001");
            assertEquals(List.of("dpd ZAM-1 0.25kg 61001"), log.events());
        }

        @Test
        @DisplayName("odrzucenie wyjątkiem to ten sam format wyniku co u InPost")
        void rejectionExceptionBecomesRejectedResult() {
            dpdFailure = new DpdRejectedException("zip not served");
            assertEquals("REJECTED: zip not served", booking(Carrier.DPD).ship("ZAM-1", 1500, "00-950"));
        }

        /**
         * Łapie: wynik, który rozpoznaje odrzucenie po tym, że powód nie jest {@code null}. Start skleja
         * {@code "REJECTED: " + e.getMessage()}, więc odrzucenie bez komunikatu daje {@code "REJECTED: null"}, a nie {@code null}.
         */
        @Test
        @DisplayName("odrzucenie bez komunikatu: REJECTED: null, jak przy sklejaniu napisów w start")
        void rejectionWithoutMessage() {
            dpdFailure = new DpdRejectedException(null);
            assertEquals("REJECTED: null", booking(Carrier.DPD).ship("ZAM-1", 1500, "00-950"));
        }

        /** Łapie: adapter łapiący {@code RuntimeException} - awaria API to nie odrzucenie przesyłki. */
        @Test
        @DisplayName("awaria techniczna DPD leci dalej jako wyjątek")
        void technicalFailurePropagates() {
            dpdFailure = new IllegalStateException("dpd unavailable");
            ShipmentBooking booking = booking(Carrier.DPD);
            assertThrows(IllegalStateException.class, () -> booking.ship("ZAM-1", 1500, "00-950"));
        }
    }

    @Nested
    @DisplayName("wybór kuriera")
    class Selection {
        /** Łapie: {@code switch (carrier)} - na {@code null} rzuca NPE, a stary kod wysyłał InPostem. */
        @Test
        @DisplayName("brak kuriera w konfiguracji (null) oznacza InPost")
        void nullCarrierMeansInPost() {
            assertEquals("IP-123", newBooking(null, inPost, dpd).ship("ZAM-1", 1000, "00-950"));
            assertEquals(1, log.count("inpost"));
        }
    }
}
