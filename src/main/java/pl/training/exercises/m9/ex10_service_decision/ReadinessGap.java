package pl.training.exercises.m9.ex10_service_decision;

/** Czego brakuje modułowi do wydzielenia (slajd 9.10: wąski interfejs, własne dane, komunikacja zdarzeniami). */
public enum ReadinessGap {
    /** Interfejs ma więcej niż {@code 5} operacji - zwykle CRUD na tabelach zamiast operacji dziedzinowych. */
    WIDE_INTERFACE,
    /** Moduł czyta albo pisze tabele innych modułów - po wydzieleniu powstałby rozproszony monolit. */
    SHARED_DATA,
    /** Moduł rozmawia z innymi synchronicznie - po wydzieleniu każde takie wywołanie przejdzie przez sieć. */
    SYNCHRONOUS_CALLS
}
