package pl.training.workshop.m6.s15_command.step2;

/**
 * Krok 2: interfejs polecenia (Command) - dane żądania ({@code args}) i odbiorca ({@code till})
 * przychodzą jako argumenty.
 *
 * <p>Dzięki temu polecenia nie mają pól i jeden obiekt polecenia może obsłużyć dowolnie wiele
 * żądań. Interfejs jest funkcyjny, więc proste polecenie może być lambdą (patrz
 * {@code S15SolutionTest}). Osobna klasa opłaca się, gdy polecenie ma własną logikę lub
 * zależności.
 */
@FunctionalInterface
public interface ConsoleCommand {
    String execute(String args, Till till);
}
