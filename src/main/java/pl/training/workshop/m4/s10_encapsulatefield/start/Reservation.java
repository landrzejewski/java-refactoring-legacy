package pl.training.workshop.m4.s10_encapsulatefield.start;

/**
 * Start: status rezerwacji to publiczne pole typu String.
 *
 * <p>Co boli: reguły przejść (NEW, potem PAID, potem USED; NEW do EXPIRED; NEW albo PAID do CANCELLED)
 * pilnuje kod klientów, i to nie zawsze. Każdy może przypisać dowolny tekst, także literówkę.
 * Nie ma miejsca, w którym da się sprawdzić albo zapisać w logu zmianę statusu, a zmiana
 * reprezentacji (np. na enum) wymaga poprawek u wszystkich klientów.
 *
 * <p>Na co patrzeć: kto zapisuje pole i z jakim warunkiem (BoxOffice). Zwróć uwagę na zachowania,
 * które dziś są ciche: co się dzieje przy drugiej płatności albo przy wejściu gościa na rezerwację
 * anulowaną. Test zapisuje je jako ZASTANE i refaktoryzacja nie może ich zmienić.
 */
public final class Reservation {
    public String status = "NEW";
}
