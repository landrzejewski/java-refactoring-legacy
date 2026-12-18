package pl.training.exercises.m4.ex01_shipping_label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Zachowanie drukowania etykiety, wspólne dla start (Twój kod) i solution. */
abstract class LabelPrintingContractTest {
    private final EventLog log = new EventLog();
    private String failOn;

    private final LabelDevice device = shipmentId -> {
        log.record("open " + shipmentId);
        return new LabelWriter() {
            @Override
            public void write(String line) {
                if (failOn != null && line.contains(failOn)) {
                    throw new IllegalStateException("brak taśmy");
                }
                log.record(line);
            }

            @Override
            public void close() {
                log.record("close " + shipmentId);
            }
        };
    };

    protected abstract LabelPrinting newPrinter(LabelDevice device);

    private static Shipment shipment() {
        return new Shipment("PRZ-41", "Anna Nowak", "ul. Lipowa 5, 60-001 Poznań", List.of(
                new Parcel("P1", new BigDecimal("2.50"), false),
                new Parcel("P2", new BigDecimal("0.80"), true),
                new Parcel("P3", new BigDecimal("4.20"), false)));
    }

    @Test
    @DisplayName("dokładna etykieta: adresy, paczki zwykłe, suma, ostrzeżenia, zamknięcie na końcu")
    void printsExactLabel() {
        assertEquals(2, newPrinter(device).print(shipment()));
        assertEquals(List.of(
                "open PRZ-41",
                "NADAWCA: ShopLegacy, ul. Magazynowa 1, Poznań",
                "ODBIORCA: Anna Nowak",
                "ADRES: ul. Lipowa 5, 60-001 Poznań",
                "PACZKA P1 2.50 kg",
                "PACZKA P3 4.20 kg",
                "RAZEM: 2 szt., 6.70 kg",
                "!!! OSTROŻNIE: P2",
                "close PRZ-41"), log.events());
    }

    /** Łapie zgubione {@code continue}: delikatna paczka nie może trafić do linii, licznika ani wagi. */
    @Test
    @DisplayName("delikatna paczka nie jest liczona ani ważona na etykiecie zbiorczej")
    void fragileParcelIsNotCounted() {
        newPrinter(device).print(shipment());
        assertEquals(0, log.count("PACZKA P2"));
        assertEquals(1, log.count("RAZEM: 2 szt., 6.70 kg"));
    }

    /**
     * Łapie wyjęcie {@code close()} z {@code finally} albo wyodrębnienie części bloku {@code try} razem
     * z zamknięciem: po błędzie drukarki zadanie i tak musi zostać zamknięte, a błąd przejść dalej.
     */
    @Test
    @DisplayName("błąd drukarki w środku etykiety: wyjątek przechodzi dalej, a zadanie jest zamknięte")
    void writerIsClosedWhenWritingFails() {
        failOn = "PACZKA P3";
        assertThrows(IllegalStateException.class, () -> newPrinter(device).print(shipment()));
        assertEquals("close PRZ-41", log.events().getLast());
        assertEquals(1, log.count("close"));
    }

    @Test
    @DisplayName("zadanie drukarki jest zamykane dokładnie raz i jako ostatnie")
    void writerIsClosedOnceAtTheEnd() {
        newPrinter(device).print(shipment());
        assertEquals(1, log.count("close"));
        assertEquals("close PRZ-41", log.events().getLast());
    }

    @Test
    @DisplayName("przesyłka z samymi delikatnymi paczkami: zero na etykiecie zbiorczej")
    void onlyFragileParcels() {
        Shipment fragileOnly = new Shipment("PRZ-42", "Jan Kowalski", "ul. Polna 2, 00-950 Warszawa",
                List.of(new Parcel("P9", new BigDecimal("1.10"), true)));
        assertEquals(0, newPrinter(device).print(fragileOnly));
        assertEquals(1, log.count("RAZEM: 0 szt., 0 kg"));
        assertEquals(1, log.count("!!! OSTROŻNIE: P9"));
    }
}
