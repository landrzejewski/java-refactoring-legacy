package pl.training.workshop.m9.s03_boundedcontexts.step2.repertoire;

/**
 * Seans w języku repertuaru: pozycja programu, którą widać na plakacie. Flaga {@code special} nazywa się tu
 * {@code guestVisit}, bo dla repertuaru oznacza spotkanie z gościem.
 */
record ProgrammeEntry(String title, String hall, String format, boolean guestVisit) {
    String poster() {
        return title + ", " + hall + ", " + format + (guestVisit ? ", spotkanie z gościem" : "");
    }
}
