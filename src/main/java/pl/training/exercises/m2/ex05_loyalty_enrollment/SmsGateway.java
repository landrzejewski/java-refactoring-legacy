package pl.training.exercises.m2.ex05_loyalty_enrollment;

/** Bramka SMS operatora - zależność NIEZARZĄDZANA: wysłanego SMS nie da się cofnąć, a każdy kosztuje. Nie zmieniaj. */
public interface SmsGateway {
    void send(String phone, String text);
}
