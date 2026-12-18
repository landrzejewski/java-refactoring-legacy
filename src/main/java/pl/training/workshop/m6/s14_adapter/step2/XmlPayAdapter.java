package pl.training.workshop.m6.s14_adapter.step2;

import pl.training.workshop.m6.s14_adapter.PaymentResult;
import pl.training.workshop.m6.s14_adapter.XmlPayGateway;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: adapter starej bramki - implementuje cel {@link PaymentGateway} i tłumaczy każde
 * wywołanie na język {@code XmlPayGateway} (adaptowanego).
 *
 * <p>Co tłumaczy: jednostki (złote na grosze; {@code Money} ma zawsze dwa miejsca po
 * przecinku, a {@code longValueExact} rzuciłby wyjątek, zamiast po cichu obciąć ułamek grosza),
 * format (XML jako tekst) i wynik (atrybuty {@code status}, {@code id}, {@code code}). Dostaje bramkę w konstruktorze i nie jest jej
 * właścicielem, więc niczego nie zamyka.
 *
 * <p>Decyzja odziedziczona po start: {@code status='ERROR'} (błędny dokument) też staje się
 * odmową, z kodem {@code XML}. Czy to odmowa, czy błąd techniczny, decyduje biznes, a nie adapter.
 */
public final class XmlPayAdapter implements PaymentGateway {
    private final XmlPayGateway xml;

    public XmlPayAdapter(XmlPayGateway xml) {
        this.xml = xml;
    }

    @Override
    public PaymentResult pay(String reservationId, Money amount) {
        long grosze = amount.amount().movePointRight(2).longValueExact();
        String response = xml.submit("<charge ref='" + reservationId + "' amount='" + grosze + "'/>");
        if (response.contains("status='OK'")) { // DECLINED i ERROR trafiają do declined(code)
            return PaymentResult.accepted(attribute(response, "id"));
        }
        return PaymentResult.declined(attribute(response, "code"));
    }

    private static String attribute(String xml, String name) {
        int start = xml.indexOf(name + "='") + name.length() + 2;
        return xml.substring(start, xml.indexOf('\'', start));
    }
}
