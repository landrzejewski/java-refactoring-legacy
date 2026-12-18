package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.util.Map;

import pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierType;

/** Jedyne miejsce, które zna rodzaje przewoźników: tłumaczy trwały kod na klasę. */
public class CarrierMapper {
    public Carrier fromRow(Map<String, Object> row) {
        String id = (String) row.get("carrier_id");
        // valueOf zostaje: nieznany kod kończy się tym samym wyjątkiem co w start
        return switch (CarrierType.valueOf((String) row.get("type"))) {
            case DPD -> new Dpd(id, (String) row.get("account"));
            case INPOST -> new InPost(id);
            case POCZTA -> new PocztaPolska(id);
        };
    }
}
