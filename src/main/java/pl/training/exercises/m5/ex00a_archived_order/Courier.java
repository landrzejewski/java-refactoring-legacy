package pl.training.exercises.m5.ex00a_archived_order;

/** Firma kurierska. W testach zapisuje zlecenia odbioru w dzienniku zdarzeń. */
public interface Courier {
    void pickUp(String orderNumber, String address);
}
