package pl.training.exercises.m7.ex03_clinic.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m7.ex03_clinic.ClinicApi;
import pl.training.exercises.m7.ex03_clinic.Doctor;
import pl.training.exercises.m7.ex03_clinic.Patient;
import pl.training.exercises.m7.ex03_clinic.SmsGateway;

public class ClinicService implements ClinicApi {

    private final Map<String, Doctor> doctors = new HashMap<>();
    private final Map<String, Patient> patients = new HashMap<>();
    private final VisitManager visits = new VisitManager(new VisitRepository());
    private int nextVisitNumber = 1;

    @Override
    public void addDoctor(Doctor doctor) {
        doctors.put(doctor.id(), doctor);
    }

    @Override
    public void addPatient(Patient patient) {
        patients.put(patient.id(), patient);
    }

    @Override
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
        LocalTime time = start.toLocalTime();
        if (time.getMinute() % 30 != 0 || time.getSecond() != 0
                || time.isBefore(LocalTime.of(8, 0)) || time.isAfter(LocalTime.of(15, 30))) {
            throw new IllegalStateException("Niedozwolona godzina wizyty");
        }
        if (visits.isTaken(doctorId, start)) {
            throw new IllegalStateException("Termin zajety");
        }
        String visitId = "V-" + nextVisitNumber++;
        visits.save(new Visit(visitId, patient, doctor, start));

        String phone = patient.phone().replace(" ", "").replace("-", "");
        if (!phone.startsWith("+")) {
            phone = "+48" + phone;
        }
        SmsGateway.send(phone, "Potwierdzenie: wizyta " + visitId + " u dr " + doctor.name()
                + " " + start.toLocalDate() + " " + time);
        return visitId;
    }

    @Override
    public int sendReminders(LocalDate today) {
        LocalDate tomorrow = today.plusDays(1);
        List<Visit> tomorrowVisits = new ArrayList<>();
        for (Visit visit : visits.all()) {
            if (visit.start().toLocalDate().equals(tomorrow)) {
                tomorrowVisits.add(visit);
            }
        }
        tomorrowVisits.sort(Comparator.comparing(Visit::start));
        int sent = 0;
        for (Visit visit : tomorrowVisits) {
            String phone = visit.patient().phone().replaceAll("[ -]", "");
            if (phone.length() == 9) {
                phone = "+48" + phone;
            }
            SmsGateway.send(phone, "Przypomnienie: jutro " + visit.start().toLocalTime()
                    + " wizyta u dr " + visit.doctor().name());
            sent++;
        }
        return sent;
    }

    @Override
    public String bill(String visitId) {
        Visit visit = visits.get(visitId);
        BigDecimal price;
        switch (visit.doctor().specialty()) {
            case "INTERNIST":
                price = new BigDecimal("150.00");
                break;
            case "CARDIOLOGIST":
                price = new BigDecimal("250.00");
                break;
            case "DERMATOLOGIST":
                price = new BigDecimal("200.00");
                break;
            default:
                price = new BigDecimal("180.00");
        }
        if (visit.patient().insured()) {
            return "Wizyta " + visit.id() + ": pacjent 0.00, NFZ " + price;
        }
        if (visit.start().getDayOfWeek() == DayOfWeek.SATURDAY) {
            price = price.multiply(new BigDecimal("1.2")).setScale(2, RoundingMode.HALF_UP);
        }
        return "Wizyta " + visit.id() + ": pacjent " + price + ", NFZ 0.00";
    }

    @Override
    public String nfzReport(YearMonth month) {
        List<Visit> insuredVisits = new ArrayList<>();
        for (Visit visit : visits.all()) {
            if (visit.patient().insured() && YearMonth.from(visit.start()).equals(month)) {
                insuredVisits.add(visit);
            }
        }
        insuredVisits.sort(Comparator.comparing(Visit::start));
        StringBuilder report = new StringBuilder("Rozliczenie NFZ " + month + "\n");
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Visit visit : insuredVisits) {
            String specialty = visit.doctor().specialty();
            BigDecimal amount;
            if (specialty.equals("CARDIOLOGIST")) {
                amount = new BigDecimal("250.00");
            } else if (specialty.equals("DERMATOLOGIST")) {
                amount = new BigDecimal("200.00");
            } else if (specialty.equals("INTERNIST")) {
                amount = new BigDecimal("150.00");
            } else {
                amount = new BigDecimal("180.00");
            }
            report.append(visit.start().toLocalDate()).append(" ").append(visit.id()).append(" ")
                    .append(specialty).append(" ").append(amount).append("\n");
            total = total.add(amount);
        }
        report.append("Razem: ").append(total).append("\n");
        return report.toString();
    }
}
