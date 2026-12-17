package pl.training.exercises.m7.ex03_clinic.solution;

import java.time.LocalDate;
import java.util.List;

/** Przypomnienia o jutrzejszych wizytach. */
public class Reminders {

    private final VisitRepository visits;
    private final PatientNotifier notifier;

    public Reminders(VisitRepository visits, PatientNotifier notifier) {
        this.visits = visits;
        this.notifier = notifier;
    }

    public int sendFor(LocalDate today) {
        LocalDate tomorrow = today.plusDays(1);
        List<Visit> tomorrowVisits = visits.findChronologically(visit -> visit.start().toLocalDate().equals(tomorrow));
        for (Visit visit : tomorrowVisits) {
            notifier.send(visit.patient(), "Przypomnienie: jutro " + visit.start().toLocalTime()
                    + " wizyta u dr " + visit.doctor().name());
        }
        return tomorrowVisits.size();
    }
}
