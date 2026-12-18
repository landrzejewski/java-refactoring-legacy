package pl.training.workshop.m5.s06_collapse_hierarchy.step3;

import java.util.Map;
import java.util.Properties;

import pl.training.workshop.m5.s06_collapse_hierarchy.NotificationService;
import pl.training.workshop.m5.s06_collapse_hierarchy.NotificationView;
import pl.training.workshop.m5.s06_collapse_hierarchy.Outbox;

/** Moduł powiadomień: tworzenie, wysyłka i zapis. */
public class NotificationCenter implements NotificationService {
    private final NotificationRouter router;
    private final NotificationTemplates templates;
    private final NotificationStore store = new NotificationStore();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NotificationCenter(Outbox outbox, Properties templates) {
        this.router = new NotificationRouter(outbox);
        this.templates = new NotificationTemplates(templates);
    }

    @Override
    public NotificationView email(String to, String body) {
        return Notification.email(to, body);
    }

    @Override
    public NotificationView sms(String phone, String body) {
        return Notification.sms(phone, body);
    }

    @Override
    public void send(NotificationView notification) {
        Notification n = (Notification) notification;
        router.route(n, templates.render(n));
    }

    @Override
    public Map<String, String> save(NotificationView notification) {
        return store.toRow((Notification) notification);
    }

    @Override
    public NotificationView load(Map<String, String> row) {
        return store.fromRow(row);
    }
}
