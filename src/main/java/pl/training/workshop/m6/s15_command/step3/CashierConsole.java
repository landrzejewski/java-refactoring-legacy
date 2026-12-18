package pl.training.workshop.m6.s15_command.step3;

import java.util.Locale;
import java.util.Map;

/**
 * Krok 3: Replace Conditional Dispatcher with Command - rejestr poleceń zamiast {@code if}.
 *
 * <p>Zmiana względem kroku 2: polecenia są w mapie pod nazwami, a {@code handle} tylko szuka
 * polecenia i je wykonuje. Brak polecenia daje ten sam komunikat co w start. Konstruktor
 * domyślny rejestruje trzy standardowe polecenia (rola klienta wzorca), drugi konstruktor
 * pozwala podać własny zestaw.
 *
 * <p>Mapa jest równoważna łańcuchowi {@code if}, bo każdy warunek porównywał nazwę z jedną
 * stałą, nazwy są rozłączne, a normalizacja ({@code toUpperCase(Locale.ROOT)}) została
 * zachowana. Uwaga: normalizowana jest nazwa z wejścia, nie klucze mapy - polecenie
 * zarejestrowane małymi literami nigdy się nie wykona.
 *
 * <p>Kiedy to przesada: dla kilku stabilnych komend, z których każda to jedna linia, zwykły
 * {@code switch} jest czytelniejszy niż klasy poleceń. Sam wzorzec nie daje też kolejkowania,
 * ponawiania ani cofania - każda z tych funkcji wymaga osobnej pracy.
 */
public final class CashierConsole {
    private final Till till = new Till();
    private final Map<String, ConsoleCommand> commands;

    public CashierConsole() {
        this(Map.of(
                "SELL", new SellCommand(),
                "REFUND", new RefundCommand(),
                "REPORT", new ReportCommand()));
    }

    public CashierConsole(Map<String, ConsoleCommand> commands) {
        this.commands = Map.copyOf(commands);
    }

    public String handle(String line) {
        String[] parts = line.strip().split(" ", 2);
        ConsoleCommand command = commands.get(parts[0].toUpperCase(Locale.ROOT)); // normalizacja jak w start
        if (command == null) {
            return "Nieznana komenda: " + parts[0];
        }
        return command.execute(parts.length > 1 ? parts[1] : "", till);
    }
}
