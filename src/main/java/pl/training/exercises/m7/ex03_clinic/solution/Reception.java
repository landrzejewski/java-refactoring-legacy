package pl.training.exercises.m7.ex03_clinic.solution;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m7.ex03_clinic.Doctor;
import pl.training.exercises.m7.ex03_clinic.Patient;

/** Rejestracja: lekarze, pacjenci i rezerwacja wizyt. */
public class Reception {

    private static final LocalTime FIRST_VISIT = LocalTime.of(8, 0);
    private static final LocalTime LAST_VISIT = LocalTime.of(15, 30);
    private static final int SLOT_MINUTES = 30;

    private final Map<String, Doctor> doctors = new HashMap<>();
    private final Map<String, Patient> patients = new HashMap<>();
    private final VisitRepository visits;
    private final PatientNotifier notifier;
    private int nextVisitNumber = 1;

    public Reception(VisitRepository visits, PatientNotifier notifier) {
        this.visits = visits;
        this.notifier = notifier;
    }

    public void addDoctor(Doctor doctor) {
        doctors.put(doctor.id(), doctor);
    }

    public void addPatient(Patient patient) {
        patients.put(patient.id(), patient);
    }

    public String book(String patientId, String doctorId, LocalDateTime start) {
        Patient patient = patients.get(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Nieznany pacjent: " + patientId);
        }
        Doctor doctor = doctors.get(doctorId);
        if (doctor == null) {
            throw new IllegalArgumentException("Nieznany lekarz: " + doctorId);
        }
        if (!doctor.workingDays().contains(start.getDayOfWeek())) {
            throw new IllegalStateException("Lekarz nie przyjmuje w tym dniu");
        }
        if (!isAllowedSlot(start.toLocalTime())) {
            throw new IllegalStateException("Niedozwolona godzina wizyty");
        }
        if (visits.existsAt(doctorId, start)) {
            throw new IllegalStateException("Termin zajety");
        }
        String visitId = "V-" + nextVisitNumber++;
        visits.save(new Visit(visitId, patient, doctor, start));
        notifier.send(patient, "Potwierdzenie: wizyta " + visitId + " u dr " + doctor.name()
                + " " + start.toLocalDate() + " " + start.toLocalTime());
        return visitId;
    }

    private static boolean isAllowedSlot(LocalTime time) {
        return time.getMinute() % SLOT_MINUTES == 0 && time.getSecond() == 0
                && !time.isBefore(FIRST_VISIT) && !time.isAfter(LAST_VISIT);
    }
}
