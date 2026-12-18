package pl.training.workshop.m7.s00_contract;

import java.util.List;

/**
 * Kontrakt sceny: przez ten interfejs testy rozmawiają z każdym wariantem {@code OrderLineImporter}.
 * Nie zmieniaj go. Uwaga na prawo Hyruma: klienci polegają nie tylko na tym, co obiecuje Javadoc,
 * ale na wszystkim, co da się zaobserwować - testy kontraktu opisują właśnie to.
 */
public interface OrderLineImport {

    /** Sprawdza linie i zwraca ich kopię. Pierwsza błędna linia przerywa import wyjątkiem. */
    List<RawLine> importLines(List<RawLine> lines);

    /** Stary punkt wejścia: tekst CSV w formacie {@code sku;ilość;cena}, jedna linia na wiersz. */
    List<RawLine> importLines(String csv);

    /** Wartość linii zaokrąglona do grosza, liczona w {@code double} jak w starym systemie. */
    double totalOf(List<RawLine> lines);
}
