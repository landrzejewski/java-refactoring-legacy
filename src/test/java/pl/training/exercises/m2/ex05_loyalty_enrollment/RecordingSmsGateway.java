package pl.training.exercises.m2.ex05_loyalty_enrollment;

import pl.training.support.EventLog;

/** Szpieg bramki SMS: zapisuje wysłane wiadomości do sprawdzenia po operacji. */
final class RecordingSmsGateway implements SmsGateway {
    private final EventLog log;

    RecordingSmsGateway(EventLog log) {
        this.log = log;
    }

    @Override
    public void send(String phone, String text) {
        log.record("sms " + phone + " " + text);
    }
}
