package pl.training.exercises.m8.ex02_quotes.solution;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.exercises.m8.ex02_quotes.QuoteService;
import pl.training.exercises.m8.ex02_quotes.Shipment;
import pl.training.exercises.m8.ex02_quotes.solution.legacy.LegacyQuotes;
import pl.training.exercises.m8.ex02_quotes.solution.modern.ModernQuotes;

/**
 * Fasada figowca: tylko kieruje ruch według tabeli tras, nie zawiera reguł cennika.
 * Stan po kroku 5: listy obsługuje nowa wycena, paczki są weryfikowane w cieniu, palety zostają w starym systemie.
 */
public class QuoteDesk implements QuoteService {

    private static final Map<String, Route> CURRENT_ROUTES = Map.of(
            "LETTER", Route.MODERN,
            "PARCEL", Route.SHADOW);

    private final QuoteService legacy;
    private final QuoteService modern;
    private final Map<String, Route> routes;
    private final DiscrepancyReport report;

    public QuoteDesk() {
        this(new LegacyQuotes(), new ModernQuotes(), CURRENT_ROUTES, new DiscrepancyReport());
    }

    public QuoteDesk(QuoteService legacy, QuoteService modern, Map<String, Route> routes, DiscrepancyReport report) {
        this.legacy = legacy;
        this.modern = modern;
        this.routes = Map.copyOf(routes);
        this.report = report;
    }

    @Override
    public BigDecimal quote(Shipment shipment) {
        return switch (routeFor(shipment.type())) {
            case LEGACY -> legacy.quote(shipment);
            case SHADOW -> quoteWithShadow(shipment);
            case MODERN -> modern.quote(shipment);
        };
    }

    /** Odpowiedź daje stary system; nowa wycena liczy się obok, a jej różnica albo awaria trafia tylko do raportu. */
    private BigDecimal quoteWithShadow(Shipment shipment) {
        BigDecimal answer = legacy.quote(shipment);
        try {
            BigDecimal candidate = modern.quote(shipment);
            if (!candidate.equals(answer)) {
                report.record(describe(shipment) + ": legacy " + answer + ", modern " + candidate);
            }
        } catch (RuntimeException failure) {
            report.record(describe(shipment) + ": modern failed: " + failure.getMessage());
        }
        return answer;
    }

    private Route routeFor(String type) {
        return routes.getOrDefault(type, Route.LEGACY);
    }

    private static String describe(Shipment shipment) {
        return shipment.type() + " " + shipment.weightGrams() + " g";
    }

    /** Tabela tras do podglądu (np. na stronie diagnostycznej). Typy spoza tabeli obsługuje stary system. */
    public Map<String, Route> routes() {
        return routes;
    }

    public DiscrepancyReport report() {
        return report;
    }
}
