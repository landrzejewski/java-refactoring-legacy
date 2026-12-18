package pl.training.workshop.m2.s07_characterization.step1;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import pl.training.workshop.m2.s07_characterization.DailyReport;
import pl.training.workshop.m2.s07_characterization.Item;
import pl.training.workshop.m2.s07_characterization.OrderRecord;

/**
 * Krok 1: szwy {@link Clock} i {@link Locale} w konstruktorze (Parameterize Constructor). Stary konstruktor
 * zostaje i przekazuje zegar systemowy oraz domyślne ustawienia regionalne, więc istniejący kod działa jak
 * dawniej. Test może teraz ustalić datę i sprawdzić ją bez maski.
 *
 * <p>Ustawienia regionalne są odczytywane przy każdym {@code render()}, jak w start - stąd {@link Supplier}.
 * Odczytywana jest kategoria {@code FORMAT}, bo tej używa {@code String.format} bez {@code Locale} w start.
 * Odczyt w konstruktorze zmieniłby moment, w którym zapada decyzja o formacie.
 */
public class DailyOrdersReport implements DailyReport {
    private final List<OrderRecord> orders;
    private final LegacyPricing pricing = new LegacyPricing();
    private final Clock clock;
    private final Supplier<Locale> locale;

    /** Punkt wejścia używany przez testy i przez stary kod - nie zmieniaj sygnatury. */
    public DailyOrdersReport(List<OrderRecord> orders) {
        this(orders, Clock.systemDefaultZone(), () -> Locale.getDefault(Locale.Category.FORMAT));
    }

    /** Szew dla testów i nowego kodu: zegar i ustawienia regionalne podane jawnie. */
    public DailyOrdersReport(List<OrderRecord> orders, Clock clock, Locale locale) {
        this(orders, clock, () -> locale);
    }

    private DailyOrdersReport(List<OrderRecord> orders, Clock clock, Supplier<Locale> locale) {
        this.orders = orders;
        this.clock = clock;
        this.locale = locale;
    }

    @Override
    public String render() {
        String header = "Raport dzienny\nData: " + LocalDateTime.now(clock) + "\n";
        Map<String, BigDecimal> perCustomer = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderRecord o : orders) {
            BigDecimal value = pricing.total(o.items().toArray(new Item[0]));
            perCustomer.merge(o.customer(), value, BigDecimal::add);
            total = total.add(value);
        }
        StringBuilder sb = new StringBuilder(header);
        for (Map.Entry<String, BigDecimal> e : perCustomer.entrySet()) {
            sb.append(e.getKey()).append(": ").append(String.format(locale.get(), "%.2f", e.getValue())).append("\n");
        }
        sb.append("Suma: ").append(String.format(locale.get(), "%.2f", total)).append("\n");
        sb.append("Zamowien: ").append(orders.size()).append("\n");
        return sb.toString();
    }
}
