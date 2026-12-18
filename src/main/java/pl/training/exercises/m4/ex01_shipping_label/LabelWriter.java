package pl.training.exercises.m4.ex01_shipping_label;

/** Otwarte zadanie drukarki etykiet. Trzeba je zamknąć zawsze, także po błędzie. Kontrakt - nie zmieniaj. */
public interface LabelWriter {
    void write(String line);

    void close();
}
