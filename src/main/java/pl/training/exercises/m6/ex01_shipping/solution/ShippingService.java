package pl.training.exercises.m6.ex01_shipping.solution;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import pl.training.exercises.m6.ex01_shipping.Parcel;
import pl.training.exercises.m6.ex01_shipping.Quote;
import pl.training.exercises.m6.ex01_shipping.ShippingDesk;

public class ShippingService implements ShippingDesk {

    @Override
    public Quote quote(Parcel parcel) {
        Carrier carrier = Carrier.fromCode(parcel.carrier());
        int grams = parcel.weightGrams();
        if (grams <= 0) {
            throw new IllegalArgumentException("Nieprawidlowa waga: " + grams + " g");
        }
        if (!carrier.accepts(grams)) {
            throw new IllegalArgumentException("Paczka za ciezka dla " + carrier.code() + ": "
                    + grams + " g (limit " + carrier.maxWeightGrams() + " g)");
        }
        return quoteFor(carrier, grams, parcel.cashOnDelivery());
    }

    @Override
    public List<Quote> offers(int weightGrams, boolean cashOnDelivery) {
        return Arrays.stream(Carrier.values())
                .filter(carrier -> carrier.accepts(weightGrams))
                .map(carrier -> quoteFor(carrier, weightGrams, cashOnDelivery))
                .sorted(Comparator.comparing(Quote::price))
                .toList();
    }

    @Override
    public String label(Parcel parcel, String trackingNumber) {
        Carrier carrier = Carrier.fromCode(parcel.carrier());
        String label = carrier.displayName()
                + " | " + BigDecimal.valueOf(parcel.weightGrams(), 3) + " kg"
                + " | " + carrier.trackingPrefix() + "-" + trackingNumber;
        return parcel.cashOnDelivery() ? label + " | POBRANIE" : label;
    }

    private static Quote quoteFor(Carrier carrier, int grams, boolean cashOnDelivery) {
        return new Quote(carrier.code(), carrier.price(grams, cashOnDelivery), carrier.deliveryDays());
    }
}
