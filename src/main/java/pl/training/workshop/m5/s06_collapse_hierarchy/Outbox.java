package pl.training.workshop.m5.s06_collapse_hierarchy;

/** Bramki wysyłki. W testach zapisują wysłane wiadomości w dzienniku zdarzeń. */
public interface Outbox {
    void email(String to, String text);

    void sms(String phone, String text);
}
