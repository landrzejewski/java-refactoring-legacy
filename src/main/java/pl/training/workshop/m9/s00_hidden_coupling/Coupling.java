package pl.training.workshop.m9.s00_hidden_coupling;

/**
 * Jedno sprzężenie między modułami: kto ({@code from}) jest związany z kim ({@code to}), w jakiej postaci
 * i po czym to widać. Postacie to tabela ze slajdu 9 „Postacie sprzężenia”.
 */
public record Coupling(String from, String to, Kind kind, String evidence) {

    public enum Kind {
        /** import, wywołanie metody - jedyna postać w pełni widoczna w analizie importów */
        CODE,
        /** odczyt albo zapis tabeli innego modułu */
        DATABASE,
        /** jedna klasa używana w kilku obszarach w różnych znaczeniach */
        MODEL,
        /** moduł czeka na drugi i przestaje działać razem z nim */
        TEMPORAL
    }

    /** Para w formacie {@code SourceDependencies}: {@code "payments -> orders"}. */
    public String pair() {
        return from + " -> " + to;
    }
}
