package pl.training.workshop.m9.s03_boundedcontexts.step2.repertoire;

/** Seans w języku repertuaru: pozycja programu, którą widać na plakacie. */
record ProgrammeEntry(String title, String hall, String format, boolean guestVisit) {
    String poster() {
        return title + ", " + hall + ", " + format + (guestVisit ? ", spotkanie z gościem" : "");
    }
}
