package pl.training.exercises.m7.ex03_clinic.solution;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import pl.training.exercises.m7.ex03_clinic.ClinicApi;
import pl.training.exercises.m7.ex03_clinic.Doctor;
import pl.training.exercises.m7.ex03_clinic.Patient;
import pl.training.exercises.m7.ex03_clinic.SmsGateway;

/**
 * Fasada modułu przychodni. Zostaje, bo jest API, z którego korzystają klienci ({@link ClinicApi}), i miejscem,
 * w którym składamy zależności. Sama nie ma logiki: deleguje do rejestracji, przypomnień i rozliczeń.
 */
public class ClinicService implements ClinicApi {

    private final Reception reception;
    private final Reminders reminders;
    private final Billing billing;

    public ClinicService() {
        this(SmsGateway::send);
    }

    public ClinicService(SmsSender sms) {
        VisitRepository visits = new VisitRepository();
        PatientNotifier notifier = new PatientNotifier(sms);
        this.reception = new Reception(visits, notifier);
        this.reminders = new Reminders(visits, notifier);
        this.billing = new Billing(visits);
    }

    @Override
    public void addDoctor(Doctor doctor) {
        reception.addDoctor(doctor);
    }

    @Override
    public void addPatient(Patient patient) {
        reception.addPatient(patient);
    }

    @Override
    public String book(String patientId, String doctorId, LocalDateTime start) {
        return reception.book(patientId, doctorId, start);
    }

    @Override
    public int sendReminders(LocalDate today) {
        return reminders.sendFor(today);
    }

    @Override
    public String bill(String visitId) {
        return billing.bill(visitId);
    }

    @Override
    public String nfzReport(YearMonth month) {
        return billing.nfzReport(month);
    }
}
