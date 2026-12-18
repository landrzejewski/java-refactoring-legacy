package pl.training.workshop.m6.s17_singleton.step3;

import java.util.Objects;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: zależność jawna w konstruktorze - pierwsze dwa kroki Inline Singleton (slajd 6.14).
 *
 * <p>Co się zmieniło: {@code TicketDesk} dostał pole {@link Tariff} i konstruktor z parametrem
 * (Feathers nazywa ten ruch Parameterize Constructor). Stary konstruktor bezargumentowy
 * przekazuje do nowego {@code PriceList.INSTANCE}, więc dotychczasowi klienci działają bez zmian.
 *
 * <p>Co to daje: test albo inny cennik (np. promocyjny) nie wymaga globalnego stanu ani zerowania
 * singletona między testami. O tym, ile cenników istnieje, decyduje kod, który składa obiekty, a
 * nie sam cennik.
 *
 * <p>Czego tu jeszcze nie ma: korzenia kompozycji, który tworzy cennik raz i przekazuje go
 * wszystkim kasom, oraz usunięcia {@code PriceList.INSTANCE} i starego konstruktora (kroki 3-4
 * Inline Singleton ze slajdu). Scena kończy się "w kierunku" usunięcia singletona.
 */
public final class TicketDesk {
    private final Tariff tariff;

    // jedyne miejsce, które jeszcze zna singleton - tymczasowy korzeń kompozycji
    public TicketDesk() {
        this(PriceList.INSTANCE);
    }

    public TicketDesk(Tariff tariff) {
        this.tariff = Objects.requireNonNull(tariff, "tariff");
    }

    public Money quote(String format, boolean online) {
        Money price = tariff.basePrice(format);
        return online ? price.plus(Money.of("2.00")) : price;
    }
}
