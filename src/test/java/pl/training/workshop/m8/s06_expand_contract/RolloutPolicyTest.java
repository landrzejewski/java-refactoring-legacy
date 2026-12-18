package pl.training.workshop.m8.s06_expand_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Właściwości polityki wdrożenia etapowego ze slajdów 8.6 („Polityka wdrożenia etapowego”, „Stabilny przydział”). */
@DisplayName("m8/s06 RolloutPolicy")
final class RolloutPolicyTest {
    private static final List<String> USERS = IntStream.range(0, 1000).mapToObj(i -> "K" + i).toList();

    private static Set<String> enabled(RolloutPolicy policy) {
        return Set.copyOf(USERS.stream().filter(policy::enabledFor).toList());
    }

    @Test
    @DisplayName("wyłącznik awaryjny wygrywa z listą i ze 100%")
    void killSwitchWins() {
        RolloutPolicy policy = new RolloutPolicy("checkout-v2", 100, Set.of("K1"), true);
        assertFalse(policy.enabledFor("K1"));
        assertEquals(Set.of(), enabled(policy));
    }

    @Test
    @DisplayName("lista użytkowników działa niezależnie od odsetka")
    void allowListIndependentOfPercent() {
        RolloutPolicy policy = new RolloutPolicy("checkout-v2", 0, Set.of("K7"), false);
        assertEquals(Set.of("K7"), enabled(policy));
    }

    @Test
    @DisplayName("ten sam użytkownik zawsze w tym samym koszyku (brak losowania przy żądaniu)")
    void stableBucket() {
        RolloutPolicy policy = new RolloutPolicy("checkout-v2", 25, Set.of(), false);
        assertEquals(enabled(policy), enabled(new RolloutPolicy("checkout-v2", 25, Set.of(), false)));
        USERS.forEach(user -> assertEquals(RolloutPolicy.bucket("checkout-v2", user), RolloutPolicy.bucket("checkout-v2", user)));
    }

    @Test
    @DisplayName("podniesienie 10% -> 25% nikomu nie odbiera funkcji")
    void raisingPercentKeepsEarlierUsers() {
        Set<String> at10 = enabled(new RolloutPolicy("checkout-v2", 10, Set.of(), false));
        Set<String> at25 = enabled(new RolloutPolicy("checkout-v2", 25, Set.of(), false));
        assertTrue(at25.containsAll(at10));
        assertTrue(at25.size() > at10.size());
    }

    @Test
    @DisplayName("koszyki od 0 do 99, odsetek mniej więcej zgodny z ustawieniem")
    void bucketsInRange() {
        USERS.forEach(user -> {
            int bucket = RolloutPolicy.bucket("checkout-v2", user);
            assertTrue(bucket >= 0 && bucket < 100);
        });
        int count = enabled(new RolloutPolicy("checkout-v2", 10, Set.of(), false)).size();
        assertTrue(count > 50 && count < 150, "10% z 1000 to około 100, jest " + count);
    }

    @Test
    @DisplayName("różne funkcje: różni pierwsi użytkownicy (sól z nazwą funkcji)")
    void featureNameSaltsBucket() {
        assertNotEquals(enabled(new RolloutPolicy("checkout-v2", 10, Set.of(), false)),
                enabled(new RolloutPolicy("friendly-greeting", 10, Set.of(), false)));
    }
}
