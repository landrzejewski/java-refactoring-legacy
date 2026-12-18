package pl.training.exercises.m9.ex10_service_decision;

/** Fakty zgłaszane jako argumenty za wydzieleniem modułu do osobnej usługi (slajd 9.10). */
public enum Driver {
    /** Zespoły czekają na siebie przy wdrożeniach. */
    DEPLOYMENTS_BLOCK_TEAMS,
    /** Obszar wymaga zupełnie innej skali niż reszta systemu. */
    DIFFERENT_SCALE,
    /** Obszar ma odmienne wymagania bezpieczeństwa lub dostępności. */
    DIFFERENT_SECURITY_OR_AVAILABILITY,
    /** Obszar ma inny cykl życia albo wymaga innej technologii (np. biblioteki dostępnej tylko na innej platformie). */
    DIFFERENT_LIFECYCLE_OR_REQUIRED_TECHNOLOGY,
    /** „Monolit jest stary/przestarzały”. */
    MONOLITH_IS_OLD,
    /** Oczekiwanie, że po podziale kod stanie się czytelniejszy. */
    CODE_HARD_TO_READ,
    /** Chęć wypróbowania nowej technologii. */
    WANTS_NEW_TECHNOLOGY,
    /** Zbyt duże klasy. */
    LARGE_CLASSES
}
