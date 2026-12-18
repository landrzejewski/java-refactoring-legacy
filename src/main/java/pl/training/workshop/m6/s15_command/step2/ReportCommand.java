package pl.training.workshop.m6.s15_command.step2;

/**
 * Krok 2: polecenie konkretne - gałąź REPORT jako obiekt. Przy jednej linii kodu osobna klasa
 * to dużo; równie dobrze może to być lambda zarejestrowana w mapie.
 */
public final class ReportCommand implements ConsoleCommand {
    @Override
    public String execute(String args, Till till) {
        return "Kasa: " + till.cash() + ", biletow: " + till.tickets();
    }
}
