package pl.training.workshop.m6.s14_adapter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "Biblioteka" starej bramki (nie zmieniamy jej) - w języku wzorca Adapter to adaptowany.
 *
 * <p>Jej pojęcia: żądanie i odpowiedź to XML jako tekst, kwota jest w groszach, a odmowa to
 * atrybut {@code status='DECLINED'} w odpowiedzi, nie wyjątek. Deterministyczna symulacja:
 * powyżej 50 000 groszy (500.00 zł) odmowa z kodem 51. Dokument, który nie pasuje do wzorca
 * (np. apostrof w numerze rezerwacji), daje {@code status='ERROR' code='XML'}.
 */
public class XmlPayGateway {
    private static final Pattern CHARGE = Pattern.compile("<charge ref='([^']+)' amount='(\\d+)'/>");

    public String submit(String xml) {
        Matcher matcher = CHARGE.matcher(xml);
        if (!matcher.matches()) {
            return "<result status='ERROR' code='XML'/>";
        }
        if (Long.parseLong(matcher.group(2)) > 50_000) {
            return "<result status='DECLINED' code='51'/>";
        }
        return "<result status='OK' id='X-" + matcher.group(1) + "'/>";
    }
}
