package pl.training.workshop.m9.s03_boundedcontexts.step3.repertoire;

/** Seans w języku repertuaru. Bez zmian względem kroku 2. */
record ProgrammeEntry(String title, String hall, String format, boolean guestVisit) {
    String poster() {
        return title + ", " + hall + ", " + format + (guestVisit ? ", spotkanie z gościem" : "");
    }
}
