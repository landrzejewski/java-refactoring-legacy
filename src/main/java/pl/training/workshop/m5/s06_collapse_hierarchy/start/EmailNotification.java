package pl.training.workshop.m5.s06_collapse_hierarchy.start;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;

/**
 * Start: cała treść podklasy to konstruktor. Brak pól, brak nadpisań - poziom hierarchii, który niczego nie
 * wyraża. Mimo to klasa jest używana: przez {@code instanceof} w routerze, przez nazwę w kluczach szablonów
 * i w kolumnie {@code type} tabeli powiadomień. Jest znacznikiem.
 */
public class EmailNotification extends Notification {
    public EmailNotification(String to, String body) {
        super(to, body, Channel.EMAIL);
    }
}
