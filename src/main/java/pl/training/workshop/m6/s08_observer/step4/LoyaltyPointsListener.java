package pl.training.workshop.m6.s08_observer.step4;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;

/** Obserwator konkretny: punkty lojalnościowe za wartość zamówienia. */
public record LoyaltyPointsListener(LoyaltyProgram loyalty) implements OrderCompletedListener {
    @Override
    public void onCompleted(OrderCompleted event) {
        loyalty.addPoints(event.customerId(), event.total());
    }
}
