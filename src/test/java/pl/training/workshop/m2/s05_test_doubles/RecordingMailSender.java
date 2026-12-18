package pl.training.workshop.m2.s05_test_doubles;

import java.util.ArrayList;
import java.util.List;

import pl.training.support.EventLog;

/** Szpieg (spy): zapamiętuje wysłane wiadomości, a test sprawdza je zwykłą asercją PO operacji. */
final class RecordingMailSender implements MailSender {
    private final List<String> recipients = new ArrayList<>();
    private final List<String> bodies = new ArrayList<>();
    private final EventLog log;

    RecordingMailSender() {
        this(new EventLog());
    }

    RecordingMailSender(EventLog log) {
        this.log = log;
    }

    @Override
    public void send(String to, String subject, String body) {
        recipients.add(to);
        bodies.add(body);
        log.record("mail " + to);
    }

    List<String> recipients() {
        return List.copyOf(recipients);
    }

    List<String> bodies() {
        return List.copyOf(bodies);
    }
}
