package pl.training.workshop.m3.s09_lsp.start;

import java.util.Set;

/**
 * Start: sala archiwalna, czyli plan miejsc zamkniętego seansu, potrzebny tylko raportom.
 * Dziedziczy po {@link Hall}, "bo też ma plan miejsc".
 * <p>Problem: {@code reserve} rzuca {@code UnsupportedOperationException}. Kontrakt
 * {@code Hall.reserve} nie przewiduje odmowy, więc podtyp wzmacnia warunek wstępny do "nigdy":
 * odrzuca każdą rezerwację, którą typ bazowy przyjmuje. Kod kompiluje się bez ostrzeżeń.
 * <p>Dlaczego to boli: kasa, która dostaje {@code Hall}, nie wie, że to sala archiwalna, i wybucha w
 * czasie działania programu. Kusi wtedy "naprawa" przez {@code instanceof ReadOnlyHall} w kasie, a
 * każdy kolejny taki podtyp dokłada następny warunek.
 * <p>Gdzie patrzeć: czego naprawdę potrzebuje raport, a czego kasa? Którą z tych obietnic sala
 * archiwalna potrafi spełnić?
 */
public class ReadOnlyHall extends Hall {
    public ReadOnlyHall(int capacity, Set<Integer> taken) {
        super(capacity, taken);
    }

    @Override
    public void reserve(int seat) {
        throw new UnsupportedOperationException("sala archiwalna - tylko do odczytu"); // łamie kontrakt Hall.reserve
    }
}
