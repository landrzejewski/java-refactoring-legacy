package pl.training.workshop.m6.s14_adapter.step3;

import java.util.Map;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.RestPayClient;
import pl.training.workshop.m6.s14_adapter.XmlPayGateway;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: logika serwisu zależy wyłącznie od {@link PaymentGateway}.
 *
 * <p>Zmiana względem kroku 2: łańcuch {@code if} po nazwie dostawcy zastąpiło wyszukanie
 * w mapie, a adaptery można podać z zewnątrz (nowy konstruktor). Nieznany dostawca daje ten sam
 * wyjątek co w start. Klucze mapy są rozłączne i porównywane dokładnie tak jak
 * {@code equals} w start, więc mapa jest wierną zamianą warunków.
 *
 * <p>Stary konstruktor zostaje jako skrót składający standardowe adaptery. To jedyne miejsce,
 * które zna biblioteki dostawców; docelowo trafi do korzenia kompozycji (moduł 3). Trzeci
 * dostawca to nowy adapter i wpis w mapie.
 *
 * <p>Kiedy Adapter to przesada: gdy dwie klasy różnią się tylko nazwami metod i obie są pod
 * kontrolą zespołu, wystarczy Rename Method. Adapter opłaca się na granicy z kodem, którego
 * nie zmienimy (biblioteka, usługa zewnętrzna).
 */
public final class CheckoutService {
    private final Map<String, PaymentGateway> gateways;

    /** Dotychczasowy konstruktor jako skrót: standardowy zestaw dwóch adapterów. */
    public CheckoutService(XmlPayGateway xml, RestPayClient rest) {
        this(Map.of("XML", new XmlPayAdapter(xml), "REST", new RestPayAdapter(rest)));
    }

    public CheckoutService(Map<String, PaymentGateway> gateways) {
        this.gateways = Map.copyOf(gateways);
    }

    public PaymentResult pay(String provider, String reservationId, Money amount) {
        PaymentGateway gateway = gateways.get(provider); // zmienione w tym kroku: mapa zamiast if
        if (gateway == null) {
            throw new IllegalArgumentException("unknown provider: " + provider);
        }
        return gateway.pay(reservationId, amount);
    }
}
