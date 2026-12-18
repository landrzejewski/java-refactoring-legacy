package pl.training.workshop.m8.s04_adr_living_docs;

/** Skrzynka nadawcza poczty. */
public interface MailOutbox {
    void send(String to, String subject);
}
