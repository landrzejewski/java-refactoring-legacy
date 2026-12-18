package pl.training.workshop.m6.s04_encapsulatefactory.step3.tickets;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: fabryka jest jedynym publicznym wejściem do tworzenia biletów (Encapsulate Classes with Factory).
 *
 * <p>Kod bez zmian względem kroku 2; zmieniło się otoczenie: klasy konkretne są pakietowe, więc nowy rodzaj
 * biletu to zmiana tylko w tym pakiecie. Koszt: każdy, kto potrzebuje biletu, musi przejść przez fabrykę -
 * także frameworki tworzące obiekty refleksją albo z JSON. Kiedy to przesada: przy jednej klasie biletu
 * i jednym kliencie fabryka nic nie ukrywa.
 */
public final class Tickets {
    private static final int VIP_FROM_ROW = 10;

    private Tickets() {
    }

    public static Ticket forSeat(String title, Money base, int row) {
        if (row >= VIP_FROM_ROW) {
            return new VipTicket(title, base, row);
        }
        return new StandardTicket(title, base, row);
    }
}
