package pl.training.workshop.m5.s06_collapse_hierarchy.start;

import java.util.Properties;

/**
 * Szablony treści z pliku {@code notification-templates.properties}. Klucz to nazwa klasy powiadomienia,
 * np. {@code EmailNotification=Dzień dobry, %s}. Plik leży poza kodem: wyszukiwanie {@code extends} go nie znajdzie.
 */
class NotificationTemplates {
    private final Properties templates;

    NotificationTemplates(Properties templates) {
        this.templates = templates;
    }

    String render(Notification notification) {
        String key = notification.getClass().getSimpleName();
        String template = templates.getProperty(key);
        if (template == null) {
            throw new IllegalStateException("no template for " + key);
        }
        return template.formatted(notification.body());
    }
}
