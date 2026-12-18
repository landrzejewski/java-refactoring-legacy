package pl.training.exercises.m8.ex02_shipping_label;

/** Kontrakt ćwiczenia: etykieta przewozowa. Nie zmieniaj. Punkt wejścia: {@code new ShippingLabel()}. */
public interface Labels {
    String render(Parcel parcel);
}
