# Moduł 7, scena s15. Wektor obserwowalnego zachowania - płatność za bilety

**Technika:** Parameterize Constructor (seam dla efektów ubocznych), test obserwujący pełny wektor zachowania · **Slajd:** 2.1 („Zachowanie obserwowalne”)
**Kod:** `start/TicketCheckout.java` · **Test:** `scripts/warsztat.sh test m7/s15` (albo ⌃R w IntelliJ na `S15ResultOnlyTest` i `S15BehaviourVectorTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s15”

## Teoria

Zachowanie obserwowalne to wszystko, co może zauważyć kod wywołujący albo otoczenie programu. Można je traktować jak wektor o kilku wymiarach: zwracana wartość, wyjątek (typ, komunikat, moment), stan obiektów po operacji, komunikacja z innymi systemami (mail, obciążenie karty), dane zapisane na zewnątrz i zależność od otoczenia. Do zachowania należy też **kolejność** skutków: mail wysłany przed obciążeniem karty informuje o płatności, która mogła się nie udać.

Test, który sprawdza tylko część wymiarów, nie wykryje zmiany w pozostałych. Zielony test tylko na wyniku metody daje fałszywe poczucie bezpieczeństwa: refaktoryzacja może zepsuć efekt uboczny, a test tego nie zobaczy. Żeby test widział efekty, kod musi mieć szwy (scena s01), przez które test podstawia rejestrujące obiekty zastępcze. Jeden wspólny dziennik dla wszystkich efektów pokazuje też ich kolejność.

## Sytuacja

`TicketCheckout.pay` obciąża kartę, oznacza rezerwację jako opłaconą i wysyła maile. Kolega "posprzątał" kod i wyciągnął wysyłkę potwierdzenia za `if`:

```java
if (charged) {
    booking.markPaid();
} else {
    CinemaMailer.send(booking.email(), "Platnosc odrzucona " + booking.id());
}
CinemaMailer.send(booking.email(), "Bilety " + booking.id() + " oplacone: " + booking.amount());
return charged ? "OK" : "DECLINED";
```

Klient z odrzuconą kartą dostaje teraz dwa maile, w tym "Bilety oplacone". `S15ResultOnlyTest` sprawdza tylko wynik (`OK`, `DECLINED`, `ERROR`) i jest zielony. Maile i obciążenia idą przez statyczne klasy, których test nie widzi.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s15 0 1` (0 = start).

1. **Seam dla maili - regresja staje się widoczna (`step1`).** Konstruktor przyjmuje `Mailer`, domyślnie `CinemaMailer::send`. Logika bez zmian.
   **Dlaczego:** najpierw test, który pokazuje błąd: `step1SeesTheRegressionThatResultOnlyTestMissed` zapisuje oba maile po odrzuceniu karty. Gdyby naprawa weszła razem z szwem, nie byłoby dowodu, że test łapie regresję.
2. **Naprawa regresji pod ochroną testu (`step2`).** Potwierdzenie wraca do gałęzi sukcesu, gałąź odmowy wysyła tylko "Platnosc odrzucona".
   **Dlaczego:** to zmiana zachowania (naprawa błędu), więc osobny commit. Wynik metody się nie zmienia, zmienia się efekt uboczny.
3. **Seam dla płatności i pełny wektor (`step3`).** Drugi parametr konstruktora `PaymentGateway`, domyślnie `CardTerminal::charge`. Test zapisuje obciążenia i maile do jednego dziennika.
   **Dlaczego:** test widzi teraz wszystkie wymiary: wynik albo wyjątek, obciążenie, mail i ich kolejność, status rezerwacji po operacji i brak efektów przy błędzie.

## Na co uważać

- Consolidate Duplicate Conditional Fragments na fragmencie, który nie był powtórzony w obu gałęziach: to nie refaktoryzacja, tylko zmiana zachowania.
- Osobne listy dla maili i obciążeń: test nie zobaczy zamiany kolejności (mail przed obciążeniem).
- Test tylko na wyniku po każdej refaktoryzacji: przepuści regresję w efektach ubocznych.
- Brak karty (`null`) to wyjątek `NullPointerException("card")` bez żadnych efektów. Ten wymiar też należy do kontraktu.

## Testy

- `S15ResultOnlyTest` - słaby test z punktu startu: sprawdza tylko wynik i jest zielony dla KAŻDEGO wariantu, także dla start i kroku 1 z regresją.
- `S15BehaviourVectorTest.step1SeesTheRegressionThatResultOnlyTestMissed` - po odrzuceniu karty w kroku 1 wychodzą dwa maile.
- `fromStep2MailsAreCorrect` - od kroku 2 maile są poprawne: jeden przy sukcesie, jeden przy odmowie, zero dla rezerwacji już opłaconej.
- `step3ObservesTheFullVector` - wynik albo wyjątek, obciążenia i maile w jednej kolejności oraz status rezerwacji dla sukcesu, odmowy, rezerwacji już opłaconej i braku karty.

## Efekt

`step3/TicketCheckout` ma dwa szwy, a test sceny obserwuje pełny wektor zachowania metody `pay`. Kolejne "porządki" w tej klasie zostaną sprawdzone we wszystkich wymiarach naraz, więc regresja z punktu startu nie przejdzie drugi raz.
