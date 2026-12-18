package pl.training.exercises.m3.ex05_carrier_strategy;

import java.math.BigDecimal;

/**
 * Kontrakt ćwiczenia: wycena wysyłki i link do śledzenia według przewoźnika. Nie zmieniaj.
 *
 * <ul>
 *   <li>{@code DPD}: 15.99 zł, paczka powyżej 10 kg +10.00 zł, limit 31.5 kg.</li>
 *   <li>{@code INPOST}: 12.99 zł, limit 25 kg.</li>
 * </ul>
 * Nieznany przewoźnik: {@code IllegalArgumentException("unknown carrier: <nazwa>")}; za ciężka paczka:
 * {@code IllegalArgumentException("parcel too heavy for <przewoźnik>: <waga> > <limit>")}.
 */
public interface CarrierDesk {
    BigDecimal quote(String carrier, BigDecimal weightKg);

    String trackingUrl(String carrier, String waybill);
}
