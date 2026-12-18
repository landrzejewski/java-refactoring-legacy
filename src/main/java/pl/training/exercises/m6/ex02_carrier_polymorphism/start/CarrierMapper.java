package pl.training.exercises.m6.ex02_carrier_polymorphism.start;

import java.util.Map;

import pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierType;

/** Odczyt przewoźnika z wiersza tabeli. */
public class CarrierMapper {
    public Carrier fromRow(Map<String, Object> row) {
        return new Carrier(
                (String) row.get("carrier_id"),
                CarrierType.valueOf((String) row.get("type")),
                (String) row.get("account"));
    }
}
