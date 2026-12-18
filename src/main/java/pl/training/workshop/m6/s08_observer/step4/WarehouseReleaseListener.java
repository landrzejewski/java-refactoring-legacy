package pl.training.workshop.m6.s08_observer.step4;

import pl.training.workshop.m6.s08_observer.Warehouse;

/** Obserwator konkretny: zwolnienie rezerwacji w magazynie. */
public record WarehouseReleaseListener(Warehouse warehouse) implements OrderCompletedListener {
    @Override
    public void onCompleted(OrderCompleted event) {
        warehouse.release(event.reservationId());
    }
}
