package pl.training.exercises.m4.ex02_parcel_cost;

/** Kontrakt ćwiczenia: wycena paczki. Nie zmieniaj. */
public interface ParcelPricing {
    ParcelQuote quote(Parcel parcel);
}
