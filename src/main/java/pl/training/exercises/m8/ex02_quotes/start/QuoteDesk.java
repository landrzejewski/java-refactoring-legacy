package pl.training.exercises.m8.ex02_quotes.start;

import java.math.BigDecimal;

import pl.training.exercises.m8.ex02_quotes.QuoteService;
import pl.training.exercises.m8.ex02_quotes.Shipment;

/** Wejście do wycen, z którego korzystają sklep internetowy i aplikacja kuriera. */
public class QuoteDesk implements QuoteService {

    private final LegacyQuoteEngine engine = new LegacyQuoteEngine();

    @Override
    public BigDecimal quote(Shipment shipment) {
        String code = switch (shipment.type()) {
            case "LETTER" -> "L";
            case "PARCEL" -> "P";
            case "PALLET" -> "PL";
            default -> shipment.type();
        };
        String declared = shipment.declaredValue() == null ? "" : shipment.declaredValue().toPlainString();
        String result = engine.calc(code, shipment.weightGrams(),
                shipment.lengthCm(), shipment.widthCm(), shipment.heightCm(), declared);
        if (result.startsWith("ERR:")) {
            throw new IllegalArgumentException(result.substring(4));
        }
        return new BigDecimal(result);
    }
}
