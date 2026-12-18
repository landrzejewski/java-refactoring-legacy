package pl.training.exercises.m6.ex10_carrier_adapter.solution;

import pl.training.exercises.m6.ex10_carrier_adapter.InPostClient;
import pl.training.exercises.m6.ex10_carrier_adapter.InPostResponse;

/** Adapter InPost: kod błędu w odpowiedzi staje się odrzuceniem. Waga i kod pocztowy idą bez zmian. */
record InPostGateway(InPostClient inPost) implements CarrierGateway {
    @Override
    public Booking book(String reference, int weightGrams, String postCode) {
        InPostResponse response = inPost.createShipment(reference, weightGrams, postCode);
        return response.code() == 0
                ? Booking.booked(response.trackingNumber())
                : Booking.rejected("inpost code " + response.code());
    }
}
