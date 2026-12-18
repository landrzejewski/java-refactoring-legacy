package pl.training.exercises.m3.ex02e_ship_order.solution.shipping;

import pl.training.exercises.m3.ex02e_ship_order.Shipping;

/** Reguły nadania paczki zależą od własnego portu {@link CourierBooking}, nie od klienta API. */
public final class ShipOrder implements Shipping {
    private final CourierBooking courier;

    public ShipOrder(CourierBooking courier) {
        this.courier = courier;
    }

    @Override
    public String ship(String orderId, String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("address required");
        }
        Booking booking = courier.book(orderId, address);
        return booking.accepted()
                ? orderId + " SHIPPED " + booking.waybill()
                : orderId + " FAILED " + booking.rejectionReason();
    }
}
