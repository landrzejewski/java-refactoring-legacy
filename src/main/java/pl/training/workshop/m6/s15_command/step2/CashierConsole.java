package pl.training.workshop.m6.s15_command.step2;

import java.util.Locale;

/**
 * Krok 2: komendy jako obiekty, stan w {@link Till}. Dyspozytor warunkowy jeszcze zostaje;
 * zmieniamy jedną rzecz naraz.
 *
 * <p>Ruchy: Extract Class dla stanu kasy i cennika ({@link Till}), Extract Interface
 * ({@link ConsoleCommand}) oraz Move Method każdej metody gałęzi do osobnej klasy polecenia
 * ({@link SellCommand}, {@link RefundCommand}, {@link ReportCommand}).
 *
 * <p>Role wzorca Polecenie: konsola to wywołujący (Invoker), {@code ConsoleCommand} to
 * interfejs polecenia, trzy klasy to polecenia konkretne, a {@code Till} to odbiorca
 * (Receiver), na którym polecenia wykonują pracę.
 *
 * <p>Bez zmian: odpowiedzi i stan kasy w całej sesji. Zostaje na następny krok: wybór
 * polecenia to nadal {@code if} po nazwie, a zestaw poleceń jest zaszyty w polach.
 */
public final class CashierConsole {
    private final Till till = new Till();
    private final ConsoleCommand sell = new SellCommand();
    private final ConsoleCommand refund = new RefundCommand();
    private final ConsoleCommand report = new ReportCommand();

    public String handle(String line) {
        String[] parts = line.strip().split(" ", 2);
        String command = parts[0].toUpperCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1] : "";
        if (command.equals("SELL")) {
            return sell.execute(args, till);
        } else if (command.equals("REFUND")) {
            return refund.execute(args, till);
        } else if (command.equals("REPORT")) {
            return report.execute(args, till);
        }
        return "Nieznana komenda: " + parts[0];
    }
}
