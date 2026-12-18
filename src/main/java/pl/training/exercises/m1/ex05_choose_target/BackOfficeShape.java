package pl.training.exercises.m1.ex05_choose_target;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Dane wejściowe ćwiczenia: które pola klasy {@code ShopBackOffice} (klasa w stylu {@code ShopManager})
 * używa każda z jej metod. Zebrane ręcznie z kodu - tak jak robi to narzędzie liczące LCOM.
 */
public final class BackOfficeShape {
    public static final Map<String, Set<String>> FIELDS_BY_METHOD;

    static {
        Map<String, Set<String>> fields = new LinkedHashMap<>();
        fields.put("addProduct", Set.of("catalog", "stock"));
        fields.put("changePrice", Set.of("catalog", "priceCache"));
        fields.put("reserveStock", Set.of("stock"));
        fields.put("price", Set.of("catalog", "priceCache"));
        fields.put("registerCustomer", Set.of("customers"));
        fields.put("addPoints", Set.of("customers", "loyaltyPoints"));
        fields.put("redeemPoints", Set.of("loyaltyPoints"));
        fields.put("subscribe", Set.of("customers", "newsletter"));
        fields.put("sendNewsletter", Set.of("newsletter", "mailer"));
        fields.put("dailyReport", Set.of("reportClock"));
        FIELDS_BY_METHOD = java.util.Collections.unmodifiableMap(fields);
    }

    private BackOfficeShape() {
    }
}
