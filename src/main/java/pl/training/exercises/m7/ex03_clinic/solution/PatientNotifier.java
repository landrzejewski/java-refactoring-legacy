package pl.training.exercises.m7.ex03_clinic.solution;

import pl.training.exercises.m7.ex03_clinic.Patient;

/** Wiadomości do pacjentów. Jedyne miejsce, które zna format numeru wymagany przez bramkę. */
public class PatientNotifier {

    private static final String COUNTRY_PREFIX = "+48";

    private final SmsSender sms;

    public PatientNotifier(SmsSender sms) {
        this.sms = sms;
    }

    public void send(Patient patient, String text) {
        sms.send(internationalNumber(patient.phone()), text);
    }

    private static String internationalNumber(String phone) {
        String digits = phone.replace(" ", "").replace("-", "");
        return digits.startsWith("+") ? digits : COUNTRY_PREFIX + digits;
    }
}
