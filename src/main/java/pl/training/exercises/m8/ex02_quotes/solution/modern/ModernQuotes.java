package pl.training.exercises.m8.ex02_quotes.solution.modern;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.IntStream;

import pl.training.exercises.m8.ex02_quotes.QuoteService;
import pl.training.exercises.m8.ex02_quotes.Shipment;

/**
 * Nowa wycena, pisana od zera na podstawie reguł, a nie przez kopiowanie starego silnika.
 * Przejęte typy: LETTER i PARCEL. Palet jeszcze nie umie - fasada kieruje je do starego systemu.
 */
public final class ModernQuotes implements QuoteService {

    private static final BigDecimal LIGHT_LETTER_PRICE = new BigDecimal("5.50");
    private static final BigDecimal HEAVY_LETTER_PRICE = new BigDecimal("8.00");
    private static final int LIGHT_LETTER_MAX_GRAMS = 500;
    private static final int LETTER_MAX_GRAMS = 1000;

    private static final BigDecimal PARCEL_BASE_PRICE = new BigDecimal("14.00");
    private static final int PARCEL_BASE_GRAMS = 5000;
    private static final int PARCEL_MAX_GRAMS = 30000;
    private static final BigDecimal PARCEL_PRICE_PER_EXTRA_KG = new BigDecimal("1.20");
    private static final int OVERSIZE_LONGEST_SIDE_CM = 100;
    private static final int OVERSIZE_SUM_OF_SIDES_CM = 200;
    private static final BigDecimal OVERSIZE_SURCHARGE = new BigDecimal("25.00");
    private static final BigDecimal INSURANCE_FREE_VALUE = new BigDecimal("500");
    private static final BigDecimal PARCEL_INSURANCE_RATE = new BigDecimal("0.01");

    private static final int GRAMS_PER_KG = 1000;

    @Override
    public BigDecimal quote(Shipment shipment) {
        return switch (shipment.type()) {
            case "LETTER" -> letter(shipment);
            case "PARCEL" -> parcel(shipment);
            default -> throw new UnsupportedOperationException("Typ jeszcze nie przejety: " + shipment.type());
        };
    }

    private static BigDecimal letter(Shipment letter) {
        if (letter.weightGrams() > LETTER_MAX_GRAMS) {
            throw new IllegalArgumentException("List moze wazyc najwyzej 1000 g");
        }
        return letter.weightGrams() <= LIGHT_LETTER_MAX_GRAMS ? LIGHT_LETTER_PRICE : HEAVY_LETTER_PRICE;
    }

    private static BigDecimal parcel(Shipment parcel) {
        if (parcel.weightGrams() > PARCEL_MAX_GRAMS) {
            throw new IllegalArgumentException("Paczka moze wazyc najwyzej 30 kg");
        }
        BigDecimal extraKilograms = BigDecimal.valueOf(startedKilogramsAbove(PARCEL_BASE_GRAMS, parcel.weightGrams()));
        BigDecimal price = PARCEL_BASE_PRICE.add(PARCEL_PRICE_PER_EXTRA_KG.multiply(extraKilograms));
        if (isOversize(parcel)) {
            price = price.add(OVERSIZE_SURCHARGE);
        }
        return money(price.add(insurance(parcel.declaredValue())));
    }

    private static int startedKilogramsAbove(int baseGrams, int weightGrams) {
        int extraGrams = Math.max(0, weightGrams - baseGrams);
        return Math.ceilDiv(extraGrams, GRAMS_PER_KG);
    }

    private static boolean isOversize(Shipment parcel) {
        int[] sides = {parcel.lengthCm(), parcel.widthCm(), parcel.heightCm()};
        return IntStream.of(sides).max().orElse(0) > OVERSIZE_LONGEST_SIDE_CM
                || IntStream.of(sides).sum() > OVERSIZE_SUM_OF_SIDES_CM;
    }

    private static BigDecimal insurance(BigDecimal declaredValue) {
        if (declaredValue == null || declaredValue.compareTo(INSURANCE_FREE_VALUE) <= 0) {
            return BigDecimal.ZERO;
        }
        return money(declaredValue.multiply(PARCEL_INSURANCE_RATE));
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
