package pl.training.exercises.m6.ex10_carrier_adapter.solution;

import pl.training.exercises.m6.ex10_carrier_adapter.DpdClient;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdParcel;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdRejectedException;

/**
 * Adapter DPD: tłumaczy gramy na kilogramy (dzielenie przez {@code 1000.0}, nie całkowite), usuwa myślnik
 * z kodu pocztowego i zamienia {@link DpdRejectedException} na odrzucenie. Inne wyjątki lecą dalej.
 */
record DpdGateway(DpdClient dpd) implements CarrierGateway {
    @Override
    public Booking book(String reference, int weightGrams, String postCode) {
        try {
            return Booking.booked(dpd.register(new DpdParcel(reference, weightGrams / 1000.0, postCode.replace("-", ""))));
        } catch (DpdRejectedException e) {
            return Booking.rejected(String.valueOf(e.getMessage())); // brak komunikatu: "null", jak przy sklejaniu w start
        }
    }
}
