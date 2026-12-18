package pl.training.workshop.m6.s14_adapter.step2;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.RestPayClient;
import pl.training.workshop.m6.s14_adapter.XmlPayGateway;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: Unify Interfaces with Adapter - klient korzysta z adapterów wspólnego interfejsu.
 *
 * <p>Role wzorca: {@code CheckoutService} to klient, {@link PaymentGateway} to cel,
 * {@link XmlPayAdapter} i {@link RestPayAdapter} to adaptery, a {@code XmlPayGateway}
 * i {@code RestPayClient} to adaptowane klasy dostawców.
 *
 * <p>Zmiana względem kroku 1: Extract Interface ({@code PaymentGateway}) i Move Method
 * ({@code payWithXml} z {@code attribute} do {@code XmlPayAdapter}, {@code payWithRest} do
 * {@code RestPayAdapter}). Pola mają typ interfejsu. Konstruktor ma tę samą sygnaturę, więc
 * klienci serwisu niczego nie zauważą.
 *
 * <p>Zostaje na następny krok: wybór dostawcy to nadal {@code if} po nazwie, a konstruktor
 * nadal zna klasy bibliotek, bo sam tworzy adaptery.
 */
public final class CheckoutService {
    private final PaymentGateway xml;
    private final PaymentGateway rest;

    public CheckoutService(XmlPayGateway xml, RestPayClient rest) {
        this.xml = new XmlPayAdapter(xml); // jedyne miejsce w serwisie, które zna klasy dostawców
        this.rest = new RestPayAdapter(rest);
    }

    public PaymentResult pay(String provider, String reservationId, Money amount) {
        if (provider.equals("XML")) {
            return xml.pay(reservationId, amount);
        } else if (provider.equals("REST")) {
            return rest.pay(reservationId, amount);
        }
        throw new IllegalArgumentException("unknown provider: " + provider);
    }
}
