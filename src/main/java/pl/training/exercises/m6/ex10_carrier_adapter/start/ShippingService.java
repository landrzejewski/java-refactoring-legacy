package pl.training.exercises.m6.ex10_carrier_adapter.start;

import pl.training.exercises.m6.ex10_carrier_adapter.Carrier;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdClient;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdParcel;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdRejectedException;
import pl.training.exercises.m6.ex10_carrier_adapter.InPostClient;
import pl.training.exercises.m6.ex10_carrier_adapter.InPostResponse;
import pl.training.exercises.m6.ex10_carrier_adapter.ShipmentBooking;

/**
 * Start: obsługa wysyłki zna szczegóły API obu kurierów - jednostki wagi, format kodu pocztowego
 * i dwa sposoby zgłaszania odrzucenia.
 */
public class ShippingService implements ShipmentBooking {
    private final Carrier carrier;
    private final InPostClient inPost;
    private final DpdClient dpd;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingService(Carrier carrier, InPostClient inPost, DpdClient dpd) {
        this.carrier = carrier;
        this.inPost = inPost;
        this.dpd = dpd;
    }

    @Override
    public String ship(String orderId, int weightGrams, String postCode) {
        if (carrier == Carrier.DPD) {
            try {
                return dpd.register(new DpdParcel(orderId, weightGrams / 1000.0, postCode.replace("-", "")));
            } catch (DpdRejectedException e) {
                return "REJECTED: " + e.getMessage();
            }
        }
        InPostResponse response = inPost.createShipment(orderId, weightGrams, postCode);
        if (response.code() == 0) {
            return response.trackingNumber();
        }
        return "REJECTED: inpost code " + response.code();
    }
}
