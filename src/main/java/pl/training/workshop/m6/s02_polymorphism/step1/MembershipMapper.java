package pl.training.workshop.m6.s02_polymorphism.step1;

import java.util.Map;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/**
 * Jedyne miejsce tworzenia członkostw (slajd „Miejsce tworzenia obiektów i granice polimorfizmu”). Ten jeden
 * {@code switch} zostaje na stałe: tłumaczy trwały kod rodzaju na klasę.
 *
 * <p>Kod z bazy nadal tłumaczy {@code MembershipType.valueOf}, więc nieznany rodzaj kończy się tym samym
 * wyjątkiem i komunikatem co w start.
 */
public class MembershipMapper {
    public Membership fromRow(Map<String, Object> row) {
        String customerId = (String) row.get("customer_id");
        MembershipType type = MembershipType.valueOf((String) row.get("type"));
        int users = (Integer) row.get("users");
        return switch (type) {
            case BASIC -> new Basic(customerId);
            case PLUS -> new Plus(customerId);
            case BUSINESS -> new Business(customerId, users);
        };
    }
}
