package pl.training.exercises.m7.ex03_clinic.solution;

/** Szew na wysyłkę SMS-ów. Interfejs ma tylko tę metodę, której przychodnia używa. */
@FunctionalInterface
public interface SmsSender {

    void send(String phone, String text);
}
