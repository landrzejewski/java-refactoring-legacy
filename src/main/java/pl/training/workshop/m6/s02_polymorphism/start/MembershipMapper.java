package pl.training.workshop.m6.s02_polymorphism.start;

import java.util.Map;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/** Odczyt członkostwa z wiersza tabeli. Jedyne miejsce, w którym powstają obiekty {@link Membership}. */
public class MembershipMapper {
    public Membership fromRow(Map<String, Object> row) {
        return new Membership(
                (String) row.get("customer_id"),
                MembershipType.valueOf((String) row.get("type")),
                (Integer) row.get("users"));
    }
}
