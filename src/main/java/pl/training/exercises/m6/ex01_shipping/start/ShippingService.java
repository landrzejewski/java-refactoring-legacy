package pl.training.exercises.m6.ex01_shipping.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.exercises.m6.ex01_shipping.Parcel;
import pl.training.exercises.m6.ex01_shipping.Quote;
import pl.training.exercises.m6.ex01_shipping.ShippingDesk;

public class ShippingService implements ShippingDesk {

    private static final String[] CARRIERS = {"AUTOMAT", "KURIER", "EKSPRES", "POCZTA"};

    @Override
    public Quote quote(Parcel parcel) {
        int limit = maxWeight(parcel.carrier());
        if (parcel.weightGrams() <= 0) {
            throw new IllegalArgumentException("Nieprawidlowa waga: " + parcel.weightGrams() + " g");
        }
        if (parcel.weightGrams() > limit) {
            throw new IllegalArgumentException("Paczka za ciezka dla " + parcel.carrier() + ": "
                    + parcel.weightGrams() + " g (limit " + limit + " g)");
        }
        return new Quote(parcel.carrier(), price(parcel.carrier(), parcel.weightGrams(), parcel.cashOnDelivery()),
                deliveryDays(parcel.carrier()));
    }

    @Override
    public List<Quote> offers(int weightGrams, boolean cashOnDelivery) {
        List<Quote> result = new ArrayList<>();
        for (String c : CARRIERS) {
            if (weightGrams > 0 && weightGrams <= maxWeight(c)) {
                result.add(new Quote(c, price(c, weightGrams, cashOnDelivery), deliveryDays(c)));
            }
        }
        result.sort(Comparator.comparing(Quote::price));
        return result;
    }

    @Override
    public String label(Parcel parcel, String trackingNumber) {
        String name;
        String prefix;
        if (parcel.carrier().equals("AUTOMAT")) {
            name = "Automat paczkowy";
            prefix = "AU";
        } else if (parcel.carrier().equals("KURIER")) {
            name = "Kurier standard";
            prefix = "KS";
        } else if (parcel.carrier().equals("EKSPRES")) {
            name = "Kurier ekspres";
            prefix = "KE";
        } else if (parcel.carrier().equals("POCZTA")) {
            name = "Poczta";
            prefix = "PP";
        } else {
            throw new IllegalArgumentException("Nieznany przewoznik: " + parcel.carrier());
        }
        String text = name + " | " + BigDecimal.valueOf(parcel.weightGrams(), 3) + " kg | " + prefix + "-" + trackingNumber;
        if (parcel.cashOnDelivery()) {
            text = text + " | POBRANIE";
        }
        return text;
    }

    private BigDecimal price(String carrier, int grams, boolean cod) {
        BigDecimal p;
        switch (carrier) {
            case "AUTOMAT":
                if (grams <= 8000) {
                    p = new BigDecimal("12.99");
                } else if (grams <= 16000) {
                    p = new BigDecimal("13.99");
                } else {
                    p = new BigDecimal("15.49");
                }
                if (cod) {
                    p = p.add(new BigDecimal("3.50"));
                }
                break;
            case "KURIER":
                int extraKg = grams <= 1000 ? 0 : (grams - 1000 + 999) / 1000;
                p = new BigDecimal("14.00").add(new BigDecimal("1.20").multiply(BigDecimal.valueOf(extraKg)));
                if (cod) {
                    p = p.add(new BigDecimal("5.00"));
                }
                break;
            case "EKSPRES":
                int extra = grams <= 1000 ? 0 : (grams - 1000 + 999) / 1000;
                p = new BigDecimal("24.00").add(new BigDecimal("0.90").multiply(BigDecimal.valueOf(extra)));
                if (cod) {
                    p = p.add(new BigDecimal("6.00"));
                }
                break;
            case "POCZTA":
                if (grams <= 1000) {
                    p = new BigDecimal("10.50");
                } else if (grams <= 2000) {
                    p = new BigDecimal("13.50");
                } else if (grams <= 5000) {
                    p = new BigDecimal("17.00");
                } else {
                    p = new BigDecimal("24.00");
                }
                if (cod) {
                    p = p.add(new BigDecimal("4.00"));
                }
                break;
            default:
                throw new IllegalArgumentException("Nieznany przewoznik: " + carrier);
        }
        return p;
    }

    private int deliveryDays(String carrier) {
        switch (carrier) {
            case "AUTOMAT":
            case "KURIER":
                return 2;
            case "EKSPRES":
                return 1;
            case "POCZTA":
                return 3;
            default:
                throw new IllegalArgumentException("Nieznany przewoznik: " + carrier);
        }
    }

    private int maxWeight(String carrier) {
        if (carrier.equals("AUTOMAT")) {
            return 25000;
        } else if (carrier.equals("KURIER")) {
            return 31500;
        } else if (carrier.equals("EKSPRES")) {
            return 40000;
        } else if (carrier.equals("POCZTA")) {
            return 20000;
        }
        throw new IllegalArgumentException("Nieznany przewoznik: " + carrier);
    }
}
