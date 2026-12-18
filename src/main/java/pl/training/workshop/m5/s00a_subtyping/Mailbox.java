package pl.training.workshop.m5.s00a_subtyping;

/** Skrzynka nadawcza sklepu. W testach zapisuje wysłane wiadomości w dzienniku zdarzeń. */
public interface Mailbox {
    void send(String to, String subject);
}
