package pl.training.workshop.m5.s04_extract_subclass;

/** Firma kurierska. W testach zapisuje zlecenia w dzienniku zdarzeń. */
public interface Courier {
    /** Umówienie terminu dostawy z klientem (potrzebne, gdy kurier wnosi przesyłkę). */
    void bookAppointment(String address);

    void pickUp(String label, int couriers);
}
