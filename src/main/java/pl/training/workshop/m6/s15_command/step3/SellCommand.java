package pl.training.workshop.m6.s15_command.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: polecenie konkretne - gałąź SELL jako obiekt. Kod gałęzi przeniesiony bez zmian,
 * tylko cennik i zmiana stanu idą przez {@link Till}.
 */
public final class SellCommand implements ConsoleCommand {
    @Override
    public String execute(String args, Till till) {
        String[] sell = args.split(" ", 2);
        if (sell.length < 2 || !sell[0].matches("\\d+")) {
            return "Blad: SELL <liczba> <tytul>";
        }
        int quantity = Integer.parseInt(sell[0]); // słabość ze start: zbyt duża liczba = wyjątek
        Money price = till.priceOf(sell[1]);
        if (price == null) {
            return "Blad: nieznany film " + sell[1];
        }
        Money total = price.times(quantity);
        till.sold(quantity, total);
        return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
    }
}
