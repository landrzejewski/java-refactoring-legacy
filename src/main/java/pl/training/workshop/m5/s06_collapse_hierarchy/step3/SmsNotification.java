package pl.training.workshop.m5.s06_collapse_hierarchy.step3;

import pl.training.workshop.m5.s06_collapse_hierarchy.Channel;

/** Start: podklasa bez pól i nadpisań, jak {@link EmailNotification}. */
public class SmsNotification extends Notification {
    public SmsNotification(String phone, String body) {
        super(phone, body, Channel.SMS);
    }
}
