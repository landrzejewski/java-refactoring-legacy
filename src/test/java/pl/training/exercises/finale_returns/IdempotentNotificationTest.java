package pl.training.exercises.finale_returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.training.exercises.finale_returns.ReturnsFixture.deliveredOrder;
import static pl.training.exercises.finale_returns.ReturnsFixture.line;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.finale_returns.start.returns.ReturnService;

/**
 * Odbiorca zdarzenia o przyjętym zwrocie musi być idempotentny (slajd 9.8, „Gwarancje dostarczenia”).
 *
 * <p><b>Dlaczego wyłączony.</b> W kodzie start nie ma zdarzeń: zwrot woła pocztę synchronicznie. Test ma
 * sens dopiero po etapie „komunikacja”, gdy zwrot zapisuje zdarzenie (np. w skrzynce nadawczej), a przekaźnik
 * dostarcza je powiadomieniom co najmniej raz.
 *
 * <p><b>Jak włączyć.</b>
 * <ol>
 *   <li>Wprowadź zdarzenie o przyjętym zwrocie, skrzynkę nadawczą i przekaźnik.</li>
 *   <li>Uzupełnij dwie metody pomocnicze na dole klasy: {@link #deliverPending()} i {@link #redeliverLast()}.
 *       Nic poza nimi nie zmieniaj.</li>
 *   <li>Usuń adnotację {@code @Disabled} z klasy i uruchom test. Bez inboxu po stronie powiadomień
 *       {@code sameEventDeliveredTwiceSendsOneEmail} powinien paść - sprawdź to, zanim dodasz deduplikację.</li>
 * </ol>
 */
@Disabled("włącz po wprowadzeniu zdarzeń i skrzynki nadawczej - instrukcja w Javadoc klasy")
@DisplayName("ćwiczenie końcowe: idempotentny odbiorca powiadomień")
final class IdempotentNotificationTest {
    private final ReturnService returns = new ReturnService();

    @BeforeEach
    void setUp() {
        ReturnsFixture.reset();
        deliveredOrder("ZAM-1", "anna@shop.example", 3, line("TEL-1", 1, "1128.51"), line("CASE-1", 2, "49.90"));
    }

    @AfterEach
    void tearDown() {
        ReturnsFixture.restoreClock();
    }

    @Test
    @DisplayName("to samo zdarzenie dostarczone dwa razy daje jeden e-mail i jedną wypłatę")
    void sameEventDeliveredTwiceSendsOneEmail() {
        returns.requestReturn("ZAM-1", "TEL-1", 1, "uszkodzony");
        deliverPending();

        redeliverLast(); // przekaźnik padł po dostarczeniu, a przed oznaczeniem wpisu jako dostarczonego

        assertEquals(1, ReturnsFixture.emails().size(), ReturnsFixture.emails().toString());
        assertEquals(1, ReturnsFixture.refunds().size(), ReturnsFixture.refunds().toString());
    }

    @Test
    @DisplayName("dwa różne zwroty z tego samego zamówienia to dwa e-maile - deduplikacja po id zdarzenia, nie zamówienia")
    void differentEventsAreNotDeduplicated() {
        returns.requestReturn("ZAM-1", "TEL-1", 1, "uszkodzony");
        returns.requestReturn("ZAM-1", "CASE-1", 1, "nie pasuje");
        deliverPending();

        assertEquals(2, ReturnsFixture.emails().size(), ReturnsFixture.emails().toString());
    }

    /** UZUPEŁNIJ: uruchom przekaźnik skrzynki nadawczej, tak jak robi to zadanie cykliczne. */
    private void deliverPending() {
        throw new UnsupportedOperationException("uzupełnij po wprowadzeniu skrzynki nadawczej");
    }

    /** UZUPEŁNIJ: dostarcz powiadomieniom jeszcze raz ostatnie dostarczone zdarzenie (to samo id zdarzenia). */
    private void redeliverLast() {
        throw new UnsupportedOperationException("uzupełnij po wprowadzeniu skrzynki nadawczej");
    }
}
